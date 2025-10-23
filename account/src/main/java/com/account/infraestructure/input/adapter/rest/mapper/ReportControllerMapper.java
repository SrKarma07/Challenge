package com.account.infraestructure.input.adapter.rest.mapper;

import com.account.domain.model.AccountStatement;
import com.account.domain.model.AccountSummary;
import com.account.domain.model.MovementDetail;
import com.account.infraestructure.input.adapter.rest.dto.AccountResponse;
import com.account.infraestructure.input.adapter.rest.dto.AccountStatementResponse;
import com.account.infraestructure.input.adapter.rest.dto.AccountStatementResponseAccountsInner;
import com.account.infraestructure.input.adapter.rest.dto.MovementResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ReportControllerMapper {

    public AccountStatementResponse toResponse(AccountStatement report) {
        AccountStatementResponse dto = new AccountStatementResponse();
        dto.setCustomerId(report.getCustomerId());
        dto.setDateFrom(report.getDateFrom());
        dto.setDateTo(report.getDateTo());

        List<AccountStatementResponseAccountsInner> accounts = new ArrayList<>();
        if (report.getAccounts() != null) {
            for (AccountSummary item : report.getAccounts()) {
                AccountStatementResponseAccountsInner inner = new AccountStatementResponseAccountsInner();

                AccountResponse acc = new AccountResponse();
                acc.setAccountNumber(item.getAccountNumber());
                acc.setType(item.getType());
                acc.setState(Boolean.TRUE.equals(item.getState()));
                acc.setBalance(item.getBalance() != null ? item.getBalance().doubleValue() : null);
                acc.setCustomerId(report.getCustomerId());
                inner.setAccount(acc);

                List<MovementResponse> movResponses = new ArrayList<>();
                if (item.getMovements() != null) {
                    for (MovementDetail md : item.getMovements()) {
                        MovementResponse mr = new MovementResponse();
                        mr.setAccountNumber(item.getAccountNumber());
                        mr.setDate(md.getDate());
                        mr.setType(md.getType());
                        mr.setValue(md.getValue() != null ? md.getValue().doubleValue() : null);
                        mr.setBalance(md.getBalance() != null ? md.getBalance().doubleValue() : null);
                        movResponses.add(mr);
                    }
                }
                inner.setMovements(movResponses);

                accounts.add(inner);
            }
        }

        dto.setAccounts(accounts);
        return dto;
    }
}
