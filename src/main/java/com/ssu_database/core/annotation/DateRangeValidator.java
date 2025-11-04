package com.ssu_database.core.annotation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;

public class DateRangeValidator implements ConstraintValidator<ValidDateRange, Object> {

    private String startDateField;
    private String endDateField;

    @Override
    public void initialize(ValidDateRange constraintAnnotation) {
        this.startDateField = constraintAnnotation.startDateField();
        this.endDateField = constraintAnnotation.endDateField();
    }

    @Override
    public boolean isValid(Object value, jakarta.validation.ConstraintValidatorContext context) {
        try {
            var startDate = (java.time.LocalDate) BeanUtils.getPropertyDescriptor(value.getClass(), startDateField)
                    .getReadMethod().invoke(value);
            var endDate = (java.time.LocalDate) BeanUtils.getPropertyDescriptor(value.getClass(), endDateField)
                    .getReadMethod().invoke(value);

            if (startDate == null || endDate == null) {
                return true; // null 값은 다른 어노테이션에서 처리
            }

            return !endDate.isBefore(startDate); //
        } catch (Exception e) {
            return false;
        }
    }
}
