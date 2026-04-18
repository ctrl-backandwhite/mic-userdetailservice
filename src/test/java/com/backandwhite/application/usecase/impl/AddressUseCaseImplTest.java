package com.backandwhite.application.usecase.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.backandwhite.common.exception.BusinessException;
import com.backandwhite.common.exception.EntityNotFoundException;
import com.backandwhite.domain.model.UserAddress;
import com.backandwhite.domain.repository.AddressRepository;
import com.backandwhite.domain.valueobject.AddressType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AddressUseCaseImplTest {

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    private AddressUseCaseImpl useCase;

    private UserAddress existing;

    @BeforeEach
    void setUp() {
        existing = UserAddress.builder().id("a1").userId("u1").label("Home").type(AddressType.HOME).line1("St 1")
                .isDefault(false).build();
    }

    @Test
    void getByUserId_delegatesToRepository() {
        when(addressRepository.findByUserId("u1")).thenReturn(List.of(existing));

        List<UserAddress> result = useCase.getByUserId("u1");

        assertThat(result).containsExactly(existing);
    }

    @Test
    void create_firstAddress_setsAsDefault() {
        when(addressRepository.countByUserId("u1")).thenReturn(0);
        when(addressRepository.save(any(UserAddress.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddress toCreate = UserAddress.builder().line1("x").isDefault(false).build();
        UserAddress result = useCase.create("u1", toCreate);

        assertThat(result.getUserId()).isEqualTo("u1");
        assertThat(result.getIsDefault()).isTrue();
        verify(addressRepository).clearDefaultByUserId("u1");
    }

    @Test
    void create_withDefaultTrue_clearsDefaults() {
        when(addressRepository.countByUserId("u1")).thenReturn(3);
        when(addressRepository.save(any(UserAddress.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddress toCreate = UserAddress.builder().line1("x").isDefault(true).build();
        UserAddress result = useCase.create("u1", toCreate);

        assertThat(result.getIsDefault()).isTrue();
        verify(addressRepository).clearDefaultByUserId("u1");
    }

    @Test
    void create_additionalNonDefault_savesWithoutClearing() {
        when(addressRepository.countByUserId("u1")).thenReturn(2);
        when(addressRepository.save(any(UserAddress.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddress toCreate = UserAddress.builder().line1("x").isDefault(false).build();
        UserAddress result = useCase.create("u1", toCreate);

        assertThat(result.getIsDefault()).isFalse();
        verify(addressRepository, never()).clearDefaultByUserId(any());
    }

    @Test
    void create_whenMaxReached_throwsBusinessException() {
        when(addressRepository.countByUserId("u1")).thenReturn(10);

        UserAddress toCreate = UserAddress.builder().line1("x").build();

        assertThatThrownBy(() -> useCase.create("u1", toCreate)).isInstanceOf(BusinessException.class);
        verify(addressRepository, never()).save(any());
    }

    @Test
    void update_happyPath_appliesFields() {
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));
        when(addressRepository.update(any(UserAddress.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddress incoming = UserAddress.builder().label("Work").type(AddressType.STORE_PICKUP).line1("L1")
                .line2("L2").city("Madrid").state("M").postalCode("28000").country("ES").phone("999").storeId("s1")
                .pickupPointId("p1").build();

        UserAddress result = useCase.update("u1", "a1", incoming);

        assertThat(result.getLabel()).isEqualTo("Work");
        assertThat(result.getType()).isEqualTo(AddressType.STORE_PICKUP);
        assertThat(result.getCity()).isEqualTo("Madrid");
        assertThat(result.getPhone()).isEqualTo("999");
        assertThat(result.getStoreId()).isEqualTo("s1");
    }

    @Test
    void update_whenNotFound_throwsEntityNotFound() {
        when(addressRepository.findById("a1")).thenReturn(Optional.empty());

        UserAddress incoming = UserAddress.builder().build();

        assertThatThrownBy(() -> useCase.update("u1", "a1", incoming)).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void update_whenNotOwner_throwsBusinessException() {
        existing.setUserId("other");
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));

        UserAddress incoming = UserAddress.builder().build();

        assertThatThrownBy(() -> useCase.update("u1", "a1", incoming)).isInstanceOf(BusinessException.class);
    }

    @Test
    void delete_happyPath_callsRepository() {
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));

        useCase.delete("u1", "a1");

        verify(addressRepository).deleteById("a1");
    }

    @Test
    void delete_whenNotFound_throwsEntityNotFound() {
        when(addressRepository.findById("a1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.delete("u1", "a1")).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void delete_whenNotOwner_throwsBusinessException() {
        existing.setUserId("other");
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.delete("u1", "a1")).isInstanceOf(BusinessException.class);
    }

    @Test
    void setDefault_happyPath_clearsAndSetsDefault() {
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));
        when(addressRepository.update(any(UserAddress.class))).thenAnswer(inv -> inv.getArgument(0));

        UserAddress result = useCase.setDefault("u1", "a1");

        assertThat(result.getIsDefault()).isTrue();
        verify(addressRepository).clearDefaultByUserId("u1");
    }

    @Test
    void setDefault_whenNotFound_throws() {
        when(addressRepository.findById("a1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.setDefault("u1", "a1")).isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void setDefault_whenNotOwner_throwsBusinessException() {
        existing.setUserId("other");
        when(addressRepository.findById("a1")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> useCase.setDefault("u1", "a1")).isInstanceOf(BusinessException.class);
    }
}
