package com.devesh.moneymanager.service;

import com.devesh.moneymanager.dto.ExpenseDto;
import com.devesh.moneymanager.dto.IncomeDto;
import com.devesh.moneymanager.dto.RecentTransactionDto;
import com.devesh.moneymanager.entity.ProfileEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static java.util.stream.Stream.concat;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IncomeService incomeService;
    private final ProfileService profileService;
    private final ExpenseService expenseService;

    public Map<String, Object> getDashboardData(){
        ProfileEntity profile = profileService.getCurrentProfile();
        Map<String, Object> returnValue = new LinkedHashMap<>();
        List<IncomeDto> latestIncome = incomeService.getLatest5IncomesForCurrentUser();
        List<ExpenseDto> latestExpense = expenseService.getLatest5ExpensesForCurrentUser();
        List<RecentTransactionDto> recentTransactions =  concat(latestIncome.stream().map(income->
                RecentTransactionDto.builder()
                .id(income.getId())
                .profileId(profile.getId())
                .name(income.getName())
                .icon(income.getIcon())
                .type("income")
                        .amount(income.getAmount())
                        .date(income.getDate())
                        .createdAt(income.getCreatedAt())
                        .updatedAt(income.getUpdatedAt())
                        .build()),
                latestExpense.stream().map(expense->
                        RecentTransactionDto.builder()
                                .id(expense.getId())
                                .profileId(profile.getId())
                                .name(expense.getName())
                                .icon(expense.getIcon())
                                .type("expense").amount(expense.getAmount()).date(expense.getDate()).createdAt(expense.getCreatedAt()).updatedAt(expense.getUpdatedAt()).build()))
                .sorted((a,b)->{
                    int compare = b.getDate().compareTo(a.getDate());
                    if(compare==0 && a.getCreatedAt() != null && b.getCreatedAt() != null){
                        return b.getCreatedAt().compareTo(a.getCreatedAt());
                    }
                    return compare;
                }).toList();
        returnValue.put("TotalBalance",incomeService.getTotalIncomesForCurrentUser().subtract(expenseService.getTotalExpensesForCurrentUser()));
        returnValue.put("TotalIncome",incomeService.getTotalIncomesForCurrentUser());
        returnValue.put("TotalExpense",expenseService.getTotalExpensesForCurrentUser());
        returnValue.put("Recent5Expenses",latestExpense);
        returnValue.put("Recent5Income",latestIncome);
        return returnValue;
    }

}
