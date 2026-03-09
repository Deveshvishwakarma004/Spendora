package com.devesh.moneymanager.service;

import com.devesh.moneymanager.dto.ExpenseDto;
import com.devesh.moneymanager.dto.IncomeDto;
import com.devesh.moneymanager.entity.CategoryEntity;
import com.devesh.moneymanager.entity.ExpenseEntity;
import com.devesh.moneymanager.entity.IncomeEntity;
import com.devesh.moneymanager.entity.ProfileEntity;
import com.devesh.moneymanager.repository.CategoryRepository;
import com.devesh.moneymanager.repository.IncomeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncomeService {
    private final IncomeRepository incomeRepository;
   private final CategoryRepository categoryRepository;
   private final ProfileService profileService;

    // Adding a new income to a database
    public IncomeDto addIncome(IncomeDto dto) {
        ProfileEntity profile = profileService.getCurrentProfile();
        CategoryEntity category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(()-> new RuntimeException("Category not found"));
        IncomeEntity newincome = toEntity(dto, profile, category);
        newincome = incomeRepository.save(newincome);
        return toDto(newincome);
    }
    // Retrieves all incomes for the current month/based on start date and end date
    public List<IncomeDto> getCurrentMonthIncomeForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentProfile();
        LocalDate currentDate = LocalDate.now();
        LocalDate startDate = currentDate.withDayOfMonth(1);
        LocalDate endDate = currentDate.withDayOfMonth(currentDate.lengthOfMonth());
        List<IncomeEntity> income = incomeRepository.findByProfileIdAndDateBetween(profile.getId(), startDate, endDate);
        return income.stream().map(this::toDto).toList();

    }

    // delete income by Id for current user
    public void deleteIncome(Long incomeId){
        ProfileEntity profile = profileService.getCurrentProfile();
        IncomeEntity income = incomeRepository.findById(incomeId).orElseThrow(()-> new RuntimeException("Income not found"));
        if(!income.getProfile().getId().equals(profile.getId())){
            throw new RuntimeException("Unauthorized request");
        }
        incomeRepository.delete(income);
    }

    // Get latest 5 incomes for current user
    public List<IncomeDto> getLatest5IncomesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentProfile();
        List<IncomeEntity> list = incomeRepository.findTop5ByProfileIdOrderByDateDesc(profile.getId());
        return list.stream().map(this::toDto).toList();
    }

    // Get total incomes for current user
    public BigDecimal getTotalIncomesForCurrentUser(){
        ProfileEntity profile = profileService.getCurrentProfile();
        BigDecimal amount = incomeRepository.findTotalIncomeByProfileId(profile.getId());
        return amount != null  ? amount : BigDecimal.ZERO;
    }
    // Filter methods
    public List<IncomeDto> findIncomesForCurrentUser(LocalDate startDate, LocalDate endDate, String keyword, Sort sort){
        ProfileEntity profile = profileService.getCurrentProfile();
        List<IncomeEntity> entity = incomeRepository.findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(profile.getId(),startDate,endDate, keyword,sort);
        return entity.stream().map(this::toDto).toList();
    }
    //helper methods
    private IncomeEntity toEntity(IncomeDto dto, ProfileEntity profile, CategoryEntity category) {
        return IncomeEntity.builder()
                .name(dto.getName())
                .icon(dto.getIcon())
                .amount(dto.getAmount())
                .date(dto.getDate())
                .profile(profile)
                .category(category)
                .build();
    }

    private IncomeDto toDto(IncomeEntity entity) {
        return IncomeDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .icon(entity.getIcon())
                .categoryName(entity.getCategory() != null ? entity.getCategory().getName() : "N/A")
                .categoryId(entity.getCategory() != null ? entity.getCategory().getId() : null)
                .amount(entity.getAmount())
                .date(entity.getDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
