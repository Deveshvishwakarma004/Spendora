package com.devesh.moneymanager.controller;

import com.devesh.moneymanager.dto.ExpenseDto;
import com.devesh.moneymanager.dto.FilterDto;
import com.devesh.moneymanager.dto.IncomeDto;
import com.devesh.moneymanager.service.ExpenseService;
import com.devesh.moneymanager.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/filter")
@RequiredArgsConstructor()
public class FilterController {
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDto dto){
        LocalDate startDate = dto.getStartDate() != null ?  dto.getStartDate() : LocalDate.MIN;
        LocalDate endDate =  dto.getEndDate() != null ?  dto.getEndDate() : LocalDate.now();
        String keyword = dto.getKeyword() != null ?  dto.getKeyword() : "";
        String sortField = dto.getSortField() != null ?  dto.getSortField() : "date";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortField) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortField);
        if("income".equals(dto.getType())){
           List<IncomeDto> incomes = incomeService.findIncomesForCurrentUser(startDate, endDate, keyword, sort);
           return ResponseEntity.status(HttpStatus.OK).body(incomes);
        }else if("expense".equals(dto.getType())){
           List<ExpenseDto> expenses =  expenseService.findExpensesForCurrentUser(startDate, endDate, keyword, sort);
           return ResponseEntity.status(HttpStatus.OK).body(expenses);
        }else{
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid Type. Must be 'income' or 'expense'");
        }
    }
}
