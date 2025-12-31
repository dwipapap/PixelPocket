# PIXELPOCKET - DATABASE LAYER

**Generated:** 2025-12-31 18:25 WIB
**Scope:** Room persistence layer
**Location:** `app/src/main/java/com/pixelpocket/app/core/database/`

---

## OVERVIEW

Centralized SQLite database handling local persistence. Manages relational data (User, Character, Finance) via Room with foreign keys, complex aggregation queries, and type converters.

---

## STRUCTURE

```
database/
├── dao/            # 8 Data Access Objects (complex SQL, Flow return types)
├── entity/         # 10 Room Entities (DB schema, foreign keys, indices)
├── converter/      # TypeConverters (Date <-> Long, List <-> String)
└── PixelPocketDatabase.kt  # DB configuration, versioning, exportSchema=true
```

---

## WHERE TO LOOK

| Task | Location | Notes |
|------|----------|-------|
| Modify Tables | `entity/*Entity.kt` | Update `PixelPocketDatabase` version after change |
| Query Data | `dao/*Dao.kt` | Interfaces with `@Query`, `@Insert`, `@Update` |
| Type Conversion | `converter/Converters.kt` | Handles non-primitive types (Date, List) |
| Migration Config | `PixelPocketDatabase.kt` | `version` and `migrations` array |

---

## CONVENTIONS (DATABASE ONLY)

### Entities
- **Naming:** Must end with `Entity` (e.g., `TransactionEntity`).
- **Indices:** Always index foreign keys and query columns (e.g., `indices = [Index("categoryId")]`).
- **Keys:** Use `Long` with `autoGenerate = true` for IDs.
- **Foreign Keys:** Define constraints explicitly (e.g., `onDelete = ForeignKey.SET_NULL`).

### DAOs
- **Naming:** Must end with `Dao` (e.g., `TransactionDao`).
- **Return Types:** `Flow<List<T>>` for reactive data, `suspend` for one-shot ops.
- **Aggregations:** Encapsulate `SUM/COUNT` logic in `@Query` (e.g., `getTotalIncome`).
- **Helpers:** Define data classes for grouping results (e.g., `CategoryTotal`) inside DAO file.

### General
- **String Enums:** **NEVER** hardcode strings in queries. Use `Constants` (e.g., `type = 'INCOME'`).
- **Versioning:** Increment `DATABASE_VERSION` in `PixelPocketDatabase` for *any* schema change.

---

## ANTI-PATTERNS (STRICT)

- ❌ **Missing Migrations:** Changing schema without providing a migration strategy (crash on update).
- ❌ **Logic in DAO:** Putting business logic in SQL instead of Repository/UseCase.
- ❌ **Blocking Main Thread:** Accessing DB on main thread (must use `suspend` or `Flow`).
- ❌ **Hardcoded Strings:** Using raw strings like `"INCOME"` instead of `Constants`.
- ❌ **Recursive Relations:** Avoid `@Relation` returning nested entities unless strictly necessary.
