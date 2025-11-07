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
            boolean isValid = !endDate.isBefore(startDate);

            if (!isValid) {
                // 1. 기본 글로벌 오류 메시지를 비활성화합니다.
                context.disableDefaultConstraintViolation();

                // 2. 새로운 오류 메시지를 생성하되, 'endDate' 필드에 연결합니다.
                context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                        .addPropertyNode(this.endDateField) // 오류를 'endDate' 필드에 지정
                        .addConstraintViolation();
            }
            return isValid;

        } catch (Exception e) {
            return false;
        }
    }
}
