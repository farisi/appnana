package net.sf.hannah.appnana.validators;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UniqueValueValidator implements ConstraintValidator<UniqueValue, Object> {

    private String field;
    private String idField;
    private Class<?> entityClass;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public void initialize(UniqueValue constraintAnnotation) {
        this.field = constraintAnnotation.field();
        this.idField = constraintAnnotation.idField();
        this.entityClass = constraintAnnotation.entity();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        try {
            Object fieldValue = getFieldValue(value, field);
            Object idValue = getFieldValue(value, idField); // bisa null di insert

            if (fieldValue == null) {
                return true;
            }

            String jpql = "SELECT count(e) FROM " + entityClass.getSimpleName() + " e WHERE e." + field + " = :fieldValue";

            if (idValue != null) {
                jpql += " AND e." + idField + " <> :idValue";
            }

            TypedQuery<Long> query = entityManager.createQuery(
                    jpql,
                    Long.class
            ).setParameter("fieldValue", fieldValue);

            if (idValue != null) {
                query.setParameter("idValue", idValue);
            }

            Long count = query.getSingleResult();
            if (count > 0) {
                addFieldError(context, field);
                return false;
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void addFieldError(ConstraintValidatorContext context, String field) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode(field)
                .addConstraintViolation();
    }
    // jika pake class 
    // private Object getFieldValue(Object object, String fieldName) throws Exception {
    //     try {
    //         Field field = object.getClass().getDeclaredField(fieldName);
    //         field.setAccessible(true);
    //         return field.get(object);
    //     } catch (NoSuchFieldException ex) {
    //         // fallback untuk record → pakai accessor
    //         Method method = object.getClass().getMethod(fieldName);
    //         return method.invoke(object);
    //     }
    // }

    private Object getFieldValue(Object object, String fieldName) {
        Class<?> clazz = object.getClass();

        try {
            // 📌 Jika RECORD
            if (clazz.isRecord()) {
                for (RecordComponent rc : clazz.getRecordComponents()) {
                    if (rc.getName().equals(fieldName)) {
                        return rc.getAccessor().invoke(object);
                    }
                }
            }

            // 📌 Jika CLASS biasa, coba cari getter
            String methodName = "get" + Character.toUpperCase(fieldName.charAt(0)) + fieldName.substring(1);
            try {
                Method method = clazz.getMethod(methodName);
                return method.invoke(object);
            } catch (NoSuchMethodException e) {
                // 📌 Jika tidak ada getter, fallback ke field langsung
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(object);
            }

        } catch (Exception e) {
            throw new RuntimeException("Tidak bisa ambil nilai field: " + fieldName, e);
        }
    }

}
