package com.example.detox.account;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.bind.annotation.*;
import static com.example.detox.common.Api.*;

@RestController
@RequestMapping("/api")
class AccountController {
    private final Accounts accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder tokens;

    AccountController(Accounts accounts, PasswordEncoder passwords, JwtEncoder tokens) {
        this.accounts = accounts;
        this.passwords = passwords;
        this.tokens = tokens;
    }

    record Credentials(String loginId, String password, String nickname) {}
    record Profile(long id, String nickname, boolean shareFocus) {}
    record Login(String token, Profile profile) {}
    record Settings(String nickname, boolean shareFocus) {}

    @PostMapping("/auth/register")
    Login register(@RequestBody Credentials input) {
        validatePassword(input.password());
        String login = required(input.loginId(), 40).toLowerCase(Locale.ROOT);
        if (!login.matches("[a-z0-9._-]{3,40}")) {
            throw error(HttpStatus.BAD_REQUEST, "아이디는 영문·숫자·점·밑줄·하이픈 3~40자로 입력해 주세요.");
        }
        var account = new Account(login, passwords.encode(input.password()), required(input.nickname(), 40));
        try {
            return issue(accounts.saveAndFlush(account));
        } catch (DataIntegrityViolationException duplicate) {
            throw error(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
    }

    @PostMapping("/auth/login")
    Login login(@RequestBody Credentials input) {
        validatePassword(input.password());
        var account = accounts.findByLoginId(required(input.loginId(), 40).toLowerCase(Locale.ROOT))
                .filter(found -> passwords.matches(input.password(), found.passwordHash))
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호를 확인해 주세요."));
        return issue(account);
    }

    @GetMapping("/me")
    Profile me(@AuthenticationPrincipal Long id) {
        return profile(account(id));
    }

    @PutMapping("/me")
    Profile update(@AuthenticationPrincipal Long id, @RequestBody Settings input) {
        var account = account(id);
        account.nickname = required(input.nickname(), 40);
        account.shareFocus = input.shareFocus();
        return profile(accounts.save(account));
    }

    private Account account(long id) {
        return accounts.findById(id).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요."));
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw error(HttpStatus.BAD_REQUEST, "비밀번호는 8자 이상, UTF-8 72바이트 이하여야 합니다.");
        }
    }

    private Login issue(Account account) {
        return new Login(SecurityConfig.token(tokens, account.id), profile(account));
    }

    private static Profile profile(Account account) {
        return new Profile(account.id, account.nickname, account.shareFocus);
    }
}
