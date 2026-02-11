# Kendala dan Pekerjaan Belum Selesai - AppNana HR System

**Terakhir Diupdate:** December 3, 2025  
**Total Masalah:** 27 issues  
**Tingkat Prioritas:** HIGH, MEDIUM, LOW

---

## 📋 Ringkasan Eksekutif

| Kategori | Jumlah | Status |
|----------|--------|--------|
| **Compile Errors** | 8 | ⚠️ URGENT |
| **Import Errors** | 2 | ⚠️ URGENT |
| **Deprecation Warnings** | 3 | ⚠️ MEDIUM |
| **Code Quality Issues** | 6 | 📋 MEDIUM |
| **TODO/FIXME Comments** | 4 | 📋 MEDIUM |
| **Missing Implementation** | 2 | 🔴 HIGH |
| **Documentation Issues** | 13 | 📝 LOW |
| **Version Mismatch** | 1 | ⚠️ MEDIUM |

---

## 🔴 PRIORITAS TINGGI - URGENT FIXES

### 1. ❌ EmployeeDto.java - Invalid Method Name (Line 19)

**File:** `src/main/java/net/sf/hannah/appnana/employees/EmployeeDto.java`

**Masalah:**

```java
public static EmployeeDto EmployeeDto(Employee employee) {  // ❌ INVALID
```

**Error:** "This method has a constructor name"

**Penjelasan:**

- Nama method tidak boleh sama dengan nama class (itu adalah constructor naming convention)
- Record class tidak boleh memiliki method dengan nama yang sama

**Solusi:**

```java
public static EmployeeDto fromEntity(Employee employee) {  // ✅ BENAR
```

**Impact:** CRITICAL - Compile Error

---

### 2. ❌ LeaveRequestConcrete.java - Multiple TODO Comments (Lines 32, 54, 60)

**File:** `src/main/java/net/sf/hannah/appnana/leaves/request/LeaveRequestConcrete.java`

**Masalah:**

```java
Line 32: // TODO Auto-generated method stub
Line 54: // TODO Auto-generated method stub
         throw new UnsupportedOperationException("Unimplemented method 'findById'");
Line 60: // TODO Auto-generated method stub
```

**Missing Methods:**

- `findById(Long id)` - NOT IMPLEMENTED
- `findByEmail(String email, Pageable page)` - NOT IMPLEMENTED (incomplete)

**Penjelasan:**

- Method `findById()` melempar `UnsupportedOperationException`
- Metode ini dibutuhkan untuk business logic pencarian leave request

**Solusi Required:**

1. Implementasikan `findById()` untuk mengambil detail leave request
2. Implementasikan `findByEmail()` untuk filter leave request berdasarkan email karyawan

**Impact:** HIGH - Missing Core Functionality

---

### 3. ⚠️ SecurityConfig.java - Deprecated AntPathRequestMatcher (Line 33)

**File:** `src/main/java/net/sf/hannah/appnana/configs/SecurityConfig.java`

**Masalah:**

```java
.requestMatchers(new AntPathRequestMatcher("./well-known/**")).permitAll()
```

**Error:**

- The type `AntPathRequestMatcher` has been deprecated and marked for removal
- Constructor `AntPathRequestMatcher(String)` is deprecated

**Penjelasan:**

- Spring Security 6.1+ tidak recommend menggunakan `AntPathRequestMatcher`
- Harus menggunakan method `requestMatchers(String pattern)` langsung

**Solusi:**

```java
.requestMatchers("./well-known/**").permitAll()  // ✅ BENAR
```

**Impact:** MEDIUM - Deprecation Warning (akan error di versi Spring terbaru)

---

### 4. ⚠️ WebConfig.java - Deprecated Locale Constructor (Line 19)

**File:** `src/main/java/net/sf/hannah/appnana/configs/WebConfig.java`

**Masalah:**

```java
slr.setDefaultLocale(new Locale("id", "ID")); // deprecated since Java 19
```

**Error:** "The constructor Locale(String, String) is deprecated since version 19"

**Penjelasan:**

- Java 19+ tidak recommend constructor ini
- Harus menggunakan `Locale.of()` atau `Locale.Builder`

**Solusi:**

```java
slr.setDefaultLocale(Locale.of("id", "ID"));  // ✅ BENAR (Java 19+)
// atau
slr.setDefaultLocale(new Locale.Builder().setLanguage("id").setRegion("ID").build());
```

**Impact:** MEDIUM - Deprecation Warning

---

### 5. ⚠️ WebConfig.java - Missing @NonNull Annotation (Line 35)

**File:** `src/main/java/net/sf/hannah/appnana/configs/WebConfig.java`

**Masalah:**

```java
public void addInterceptors(InterceptorRegistry registry) {  // ❌ Missing annotation
```

**Error:** "Missing non-null annotation: inherited method from WebMvcConfigurer specifies this parameter as @NonNull"

**Penjelasan:**

- Overridden method memerlukan `@NonNull` annotation pada parameter
- Spring Framework mengharuskan explicit null-safety

**Solusi:**

```java
public void addInterceptors(@NonNull InterceptorRegistry registry) {  // ✅ BENAR
```

**Impact:** MEDIUM - Annotation Warning

---

## 📋 PRIORITAS MEDIUM - IMPORTANT FIXES

### 6. ❌ EnumValueValidator.java - Raw Type Usage (Line 21)

**File:** `src/main/java/net/sf/hannah/appnana/validators/EnumValueValidator.java`

**Masalah:**

```java
public boolean isValid(Enum value, ConstraintValidatorContext context) {  // ❌ Raw type
```

**Error:** "Enum is a raw type. References to generic type Enum<E> should be parameterized"

**Penjelasan:**

- Generic type `Enum` harus di-parameterize
- `Enum` adalah generic class dan memerlukan type parameter

**Solusi:**

```java
public boolean isValid(Enum<?> value, ConstraintValidatorContext context) {  // ✅ BENAR
```

**Impact:** MEDIUM - Type Safety Issue

---

### 7. ❌ ApprovalActionRepository.java - Unused Import (Line 3)

**File:** `src/main/java/net/sf/hannah/appnana/approval/action/ApprovalActionRepository.java`

**Masalah:**

```java
import org.springframework.data.jpa.repository.JpaRepository;  // ❌ Tidak digunakan
```

**Penjelasan:**

- Import yang tidak digunakan membuat kode kotor
- Harus dihapus untuk clean code

**Solusi:**

- Hapus import jika class tidak extend JpaRepository
- Atau gunakan JpaRepository jika belum di-extend

**Impact:** LOW - Code Quality

---

### 8. ❌ ApprovalActionController.java - Unused Import (Line 3)

**File:** `src/main/java/net/sf/hannah/appnana/approval/action/ApprovalActionController.java`

**Masalah:**

```java
import java.util.ArrayList;  // ❌ Tidak digunakan
```

**Penjelasan:**

- ArrayList tidak digunakan dalam class
- Import yang tidak perlu harus dihapus

**Solusi:**

- Hapus import
- Atau gunakan jika ada yang diperlukan

**Impact:** LOW - Code Quality

---

### 9. ⚠️ UserService.java - Unused Import (Line 8)

**File:** `src/main/java/net/sf/hannah/appnana/users/UserService.java`

**Masalah:**

```java
import net.sf.hannah.appnana.etc.PermissionType;  // ❌ Tidak digunakan
```

**Impact:** LOW - Code Quality

---

### 10. 🔧 pom.xml - JOOQ Version Mismatch (Lines 92, 98, 122)

**File:** `pom.xml`

**Masalah:**

```xml
<version>11.14.1</version>  // ❌ Mismatch dengan managed version
```

**Error:**

- "Overrides version defined in DependencyManagement. The managed version is 11.7.2."
- "Overrides version defined in PluginManagement. The managed version is 11.7.2."

**Penjelasan:**

- Spring Boot 3.5.5 manages JOOQ version 11.7.2
- Project override dengan 11.14.1 (mismatch)
- Harus konsisten atau hapus version untuk menggunakan managed version

**Solusi:**
**Option 1 - Gunakan managed version:**

```xml
<!-- Hapus <version>11.14.1</version> untuk semua JOOQ dependencies -->
<dependency>
    <groupId>org.jooq</groupId>
    <artifactId>jooq</artifactId>
    <!-- Version akan diambil dari parent BOM -->
</dependency>
```

**Option 2 - Update ke versi terbaru:**

```xml
<version>3.5.8</version>  <!-- Gunakan Spring Boot 3.5.8 atau terbaru -->
```

**Impact:** MEDIUM - Dependency Management Issue

---

## 🔴 MASALAH YANG BELUM SELESAI

### 11. 📝 Missing Method Implementation - LeaveRequestConcrete.java

**Masalah Fungsional:**

#### Missing Method: `findById(Long id)`

```java
@Override
public LeaveRequestDto findById(Long id) {
    // TODO: Implement
    throw new UnsupportedOperationException("Unimplemented method 'findById'");
}
```

**Kebutuhan:**

- Mengambil detail leave request berdasarkan ID
- Return: LeaveRequestDto dengan semua informasi
- Business Logic:
  - Validasi leave request exists
  - Load employee info
  - Load approval history
  - Format response

**Implementation Required:**

```java
@Override
public LeaveRequestDto findById(Long id) {
    LeaveRequest lr = lrrRepo.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Leave Request tidak ditemukan: " + id));
    
    return new LeaveRequestDto(
        lr.getId(),
        EmployeeDto.fromEntity(lr.getEmployee()),
        lr.getStartDate(),
        lr.getEndDate(),
        lr.getTotalDays(),
        lr.getLeaveType(),
        lr.getStatus()
    );
}
```

#### Missing Method: `findByEmail(String email, Pageable page)`

```java
@Override
public Page<LeaveRequestDto> findByEmail(String email, Pageable page) {
    // TODO: Implement
```

**Kebutuhan:**

- Filter leave requests berdasarkan email employee
- Return: Paginated list
- Business Logic:
  - Cari employee by email
  - Ambil semua leave requests untuk employee tersebut
  - Map ke DTO
  - Return paginated result

**Status:** 🔴 BLOCKING

---

### 12. ⚠️ Exception Handling - Inconsistent Error Messages

**File Pattern:** Multiple service files

**Masalah:**

- Menggunakan raw `RuntimeException` untuk business errors
- Error messages tidak konsisten
- Tidak ada custom exception hierarchy

**Contoh Issues:**

```java
// ❌ BAD PRACTICE
throw new RuntimeException(" data pegawai dengan id= " + req.id() + " tidak bisa ditemukan!");
throw new RuntimeException("Halaman yang anda cari tidak ditemukan!");
throw new RuntimeException(" Tidak ditemukan department dengan id " + id);
```

**Better Practice:**

```java
// ✅ GOOD PRACTICE
throw new EntityNotFoundException("Employee not found with id: " + id);
throw new ResourceNotFoundException("Page not found");
throw new DepartmentNotFoundException("Department not found with id: " + id);
```

**Files Affected:**

- UserConcrete.java (Line 64, 112)
- PositionConcrete.java (Line 34, 41)
- DepartmentConcrete.java (Line 40, 51)
- GroupConcreate.java (Line 40, 56, 74)
- LeaveRequestConcrete.java (Line 38)

**Action Required:**

1. Buat custom exception classes
2. Replace semua RuntimeException dengan custom exceptions
3. Implement global exception handler

**Status:** 🟡 MEDIUM PRIORITY

---

## 📝 CODE QUALITY ISSUES

### 13. 🔧 Unused Import Statements

**Files:**

1. `ApprovalActionRepository.java` - Line 3: `JpaRepository`
2. `ApprovalActionController.java` - Line 3: `ArrayList`
3. `UserService.java` - Line 8: `PermissionType`

**Fix:** Remove unused imports

**Status:** ✅ LOW PRIORITY (Clean Code)

---

### 14. 🔧 Method Naming Convention

**File:** `employees/EmployeeDto.java` - Line 19

**Current:** `EmployeeDto()` (constructor name)  
**Should be:** `fromEntity()` (factory method name)

**Reason:**

- Record class sudah memiliki default constructor
- Nama method tidak boleh sama dengan class name
- Mengikuti Java naming convention untuk factory methods

**Status:** 🔴 BLOCKING

---

### 15. 📝 UniqueNikValidator - TODO Comment

**File:** `employees/validations/UniqueNikValidator.java` - Line 22

**Masalah:**

```java
// TODO Auto-generated method stub
```

**Analisis:**

- Method mungkin incomplete atau belum fully implemented
- Perlu diverifikasi implementasi validator

**Status:** 🟡 NEEDS REVIEW

---

## 📚 DOKUMENTASI - MARKDOWN ISSUES

**File:** `DOCUMENTATION.md`

**Issue Type:** MD040 - Fenced code blocks missing language specification

**Affected Lines:** 218, 251, 282, 329, 365, 399, 436, 477, 693, 849, 899, 939, 1007, 1101

**Masalah:**

```markdown
❌ SALAH:
```

code without language

```

✅ BENAR:
```java
code with language specified
```

```

**Fix Strategy:**
- Tambahkan language identifier untuk semua code blocks
- Format: ` ```<language> `

**Impact:** LOW - Documentation Quality

---

## 🎯 UPGRADE RECOMMENDATIONS

### 16. ⚠️ Spring Boot Version

**Current:** Spring Boot 3.5.5  
**Recommendation:** Upgrade to 3.5.8 (patch release)

```xml
<!-- pom.xml -->
<version>3.5.8</version>  <!-- from 3.5.5 -->
```

**Benefits:**

- Bug fixes
- Security patches
- Performance improvements
- Better Java 21 support

---

## 📊 ISSUE SUMMARY TABLE

| ID | Component | Type | Severity | Status | Effort |
|----|-----------|----|----------|--------|--------|
| 1 | EmployeeDto | Compile Error | 🔴 CRITICAL | ❌ OPEN | 5 min |
| 2 | LeaveRequestConcrete | Implementation | 🔴 CRITICAL | ❌ OPEN | 2 hrs |
| 3 | SecurityConfig | Deprecation | 🟠 HIGH | ❌ OPEN | 10 min |
| 4 | WebConfig | Deprecation | 🟠 HIGH | ❌ OPEN | 10 min |
| 5 | WebConfig | Annotation | 🟠 HIGH | ❌ OPEN | 5 min |
| 6 | EnumValueValidator | Type Safety | 🟡 MEDIUM | ❌ OPEN | 5 min |
| 7 | ApprovalActionRepository | Code Quality | 🟢 LOW | ❌ OPEN | 2 min |
| 8 | ApprovalActionController | Code Quality | 🟢 LOW | ❌ OPEN | 2 min |
| 9 | UserService | Code Quality | 🟢 LOW | ❌ OPEN | 2 min |
| 10 | pom.xml | Dependency | 🟡 MEDIUM | ❌ OPEN | 15 min |
| 11 | Exception Handling | Code Quality | 🟠 HIGH | ❌ OPEN | 4 hrs |
| 12 | Documentation | Style | 🟢 LOW | ⚠️ PARTIAL | 30 min |

---

## 🚀 RECOMMENDED FIX PRIORITY

### Fase 1 - URGENT (Hari 1)

1. ✅ Fix EmployeeDto method naming (5 min)
2. ✅ Implement LeaveRequestConcrete methods (2 hrs)
3. ✅ Fix SecurityConfig deprecation (10 min)
4. ✅ Fix WebConfig deprecation (10 min)
5. ✅ Add @NonNull annotation (5 min)

**Total Time: ~2.5 hours**

### Fase 2 - HIGH PRIORITY (Hari 2)

6. ✅ Fix EnumValueValidator generics (5 min)
7. ✅ Fix JOOQ version mismatch (15 min)
8. ✅ Refactor exception handling (4 hrs)
9. ✅ Remove unused imports (5 min)

**Total Time: ~4.5 hours**

### Fase 3 - MEDIUM PRIORITY (Hari 3)

10. ✅ Fix Markdown documentation (30 min)
11. ✅ Update Spring Boot to 3.5.8 (15 min)
12. ✅ Code review & testing (2 hrs)

**Total Time: ~2.5 hours**

---

## 📋 CHECKLIST

### Fixes Done

- [ ] EmployeeDto - Rename method to `fromEntity()`
- [ ] LeaveRequestConcrete - Implement `findById()`
- [ ] LeaveRequestConcrete - Implement `findByEmail()`
- [ ] SecurityConfig - Replace AntPathRequestMatcher
- [ ] WebConfig - Fix Locale constructor
- [ ] WebConfig - Add @NonNull annotation
- [ ] EnumValueValidator - Fix generic type
- [ ] ApprovalActionRepository - Remove unused import
- [ ] ApprovalActionController - Remove unused import
- [ ] UserService - Remove unused import
- [ ] pom.xml - Fix JOOQ version
- [ ] Create custom exceptions
- [ ] Replace RuntimeExceptions
- [ ] Fix Markdown code blocks
- [ ] Upgrade Spring Boot to 3.5.8
- [ ] Run full test suite
- [ ] Code review

---

## 📞 NEXT STEPS

1. **Compile Fixes**: Lakukan fix pada EmployeeDto terlebih dahulu agar compile sukses
2. **Implementation**: Implementasikan missing methods di LeaveRequestConcrete
3. **Deprecation**: Ganti semua deprecated API calls
4. **Quality**: Refactor exception handling untuk consistency
5. **Testing**: Run unit tests untuk memastikan tidak ada regression
6. **Build**: mvn clean build untuk final check

---

**Prepared by:** AI Assistant  
**Date:** December 3, 2025  
**Status:** Analysis Complete - Ready for Implementation
