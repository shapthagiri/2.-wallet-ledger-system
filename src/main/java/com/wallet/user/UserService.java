package com.wallet.user;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Locale;
import org.springframework.transaction.annotation.Transactional;
import com.wallet.user.dto.RegisterRequest;
import com.wallet.user.dto.RegisterResponse;
import com.wallet.common.exception.EmailAlreadyExistsException;
import com.wallet.account.WalletAccountRepository;
import com.wallet.account.WalletAccount;
import com.wallet.ledger.LedgerAccount;
import com.wallet.ledger.LedgerAccountRepository;
import com.wallet.ledger.LedgerAccountType;
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final WalletAccountRepository walletAccountRepository;
    private final LedgerAccountRepository ledgerAccountRepository;

    public UserService(
            UserRepository userRepository,
            WalletAccountRepository walletAccountRepository,
            LedgerAccountRepository ledgerAccountRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.walletAccountRepository = walletAccountRepository;
        this.ledgerAccountRepository = ledgerAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private String normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void checkEmailAvailability(String email){
        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException("Email is already registered");
        }
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request){
        String normalizedEmail = normalizeEmail(request.email()); // reads email from record
        checkEmailAvailability(normalizedEmail);
        String hashedPassword = passwordEncoder.encode(request.password()); // reads password from record
        User user = new User(normalizedEmail, hashedPassword);
        User savedUser = userRepository.save(user); // saves the entity
        WalletAccount walletAccount = new WalletAccount(savedUser);

        WalletAccount savedWallet =
                walletAccountRepository.save(walletAccount);

        LedgerAccount ledgerAccount = new LedgerAccount(
                "WALLET-" + savedWallet.getId(),
                "Wallet Liability - " + savedWallet.getId(),
                LedgerAccountType.LIABILITY,
                savedWallet.getCurrency(),
                savedWallet
        );

        ledgerAccountRepository.save(ledgerAccount);
        return new RegisterResponse(    // Creates a safe API response
                savedUser.getId(),   // gets the persisted user's ID
                savedUser.getEmail(),
                "Registration successful"
        );
    }
}
