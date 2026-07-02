package com.abcbank.ekyc.service.impl;

import com.abcbank.ekyc.domain.constant.AccountStatus;
import com.abcbank.ekyc.domain.entity.UserAccount;
import com.abcbank.ekyc.dto.request.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.response.AccountRegistrationResponse;
import com.abcbank.ekyc.exception.DuplicateRecordException;
import com.abcbank.ekyc.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AccountServiceImplTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private AccountRegistrationRequest request;

    @BeforeEach
    void setUp() {
        request = new AccountRegistrationRequest();
        request.setFullName("Nguyễn Văn A");
        request.setPhone("0912345678");
        request.setEmail("nguyenvana@gmail.com");
        request.setCitizenId("001099001234");
    }

    @Test
    void testRegisterAccount_Success() {
        // === GIVEN ===
        UserAccount savedAccount = new UserAccount();
        savedAccount.setId(1L);
        savedAccount.setFullName(request.getFullName());
        savedAccount.setPhone(request.getPhone());
        savedAccount.setEmail(request.getEmail());
        savedAccount.setCitizenId(request.getCitizenId());
        savedAccount.setStatus(AccountStatus.PENDING);

        when(userAccountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(false);
        when(userAccountRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userAccountRepository.save(any(UserAccount.class))).thenReturn(savedAccount);

        // === WHEN ===
        AccountRegistrationResponse response = accountService.registerAccount(request);

        // === THEN ===
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertNull(response.getAccountNumber());
        assertEquals(AccountStatus.PENDING, response.getStatus());

        verify(userAccountRepository, times(1)).existsByCitizenId(request.getCitizenId());
        verify(userAccountRepository, times(1)).existsByEmail(request.getEmail());
        verify(userAccountRepository, times(1)).save(any(UserAccount.class));
    }

    @Test
    void testRegisterAccount_DuplicateCitizenId_ThrowsException() {
        // === GIVEN ===
        when(userAccountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(true);

        // === WHEN & THEN ===
        DuplicateRecordException exception = assertThrows(DuplicateRecordException.class, () -> {
            accountService.registerAccount(request);
        });

        assertEquals("Số CCCD đã được đăng ký trên hệ thống.", exception.getMessage());

        verify(userAccountRepository, times(1)).existsByCitizenId(request.getCitizenId());
        verify(userAccountRepository, never()).existsByEmail(anyString());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void testRegisterAccount_DuplicateEmail_ThrowsException() {
        // === GIVEN ===
        when(userAccountRepository.existsByCitizenId(request.getCitizenId())).thenReturn(false);
        when(userAccountRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // === WHEN & THEN ===
        DuplicateRecordException exception = assertThrows(DuplicateRecordException.class, () -> {
            accountService.registerAccount(request);
        });

        assertEquals("Địa chỉ email đã được đăng ký trên hệ thống.", exception.getMessage());

        verify(userAccountRepository, times(1)).existsByCitizenId(request.getCitizenId());
        verify(userAccountRepository, times(1)).existsByEmail(request.getEmail());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }
}
