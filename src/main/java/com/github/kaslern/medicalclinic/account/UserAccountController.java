package com.github.kaslern.medicalclinic.account;

import com.github.kaslern.medicalclinic.account.dto.PasswordChangeCommand;
import com.github.kaslern.medicalclinic.account.dto.UserAccountCreateCommand;
import com.github.kaslern.medicalclinic.account.dto.UserAccountDto;
import com.github.kaslern.medicalclinic.account.dto.UserAccountUpdateCommand;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Accounts", description = "Account catalog: add, remove, browse or change accounts")
@Slf4j
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class UserAccountController {

    private final UserAccountService userAccountService;

    @PostMapping
    public ResponseEntity<UserAccountDto> addAccount(@Valid @RequestBody UserAccountCreateCommand command) {
        UserAccountDto saved = userAccountService.createAccount(command);
        return ResponseEntity.created(URI.create("/accounts/" + saved.id())).body(saved);
    }

    @GetMapping
    public List<UserAccountDto> findAll() {
        return userAccountService.findAll();
    }

    @GetMapping("/{id}")
    public UserAccountDto findById(@PathVariable UUID id) {
       return userAccountService.findById(id);
    }

    @PutMapping("/{id}")
    public UserAccountDto updateAccount(@PathVariable UUID id, @Valid @RequestBody UserAccountUpdateCommand command) {
        return userAccountService.updateAccount(id, command);
    }

    @PatchMapping("/{id}/password")
    public UserAccountDto changePassword(@PathVariable UUID id, @Valid @RequestBody PasswordChangeCommand command) {
        return userAccountService.changePassword(id, command);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByEmail(@PathVariable UUID id) {
        userAccountService.deleteById(id);
    }




}
