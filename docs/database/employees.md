[← Local database ER diagrams](README.md)

# Employees

Staff of a business, including each person's schedule and the services they can provide. Also stores the
invitations the business has issued. Written by `EmployeeDataSourceImpl` and `EmployeeInvitationDataSourceImpl`.

```mermaid
erDiagram
    BUSINESS ||--o{ EMPLOYEE : "employs (CASCADE)"
    BUSINESS ||--o{ EMPLOYEE_INVITATION : "issues (CASCADE)"
    EMPLOYEE ||--o{ EMPLOYEE_DAY_SCHEDULE : "has (CASCADE)"
    EMPLOYEE ||--o{ EMPLOYEE_WORKING_TIME : "has (CASCADE)"
    EMPLOYEE ||--o{ EMPLOYEE_DAY_OFF : "has (CASCADE)"
    EMPLOYEE ||--o{ EMPLOYEE_EXTRA_WORK_DAY : "has (CASCADE)"
    EMPLOYEE ||--o{ EMPLOYEE_SERVICE_SNAPSHOT : "can provide (CASCADE)"

    BUSINESS {
        uuid id PK
    }

    EMPLOYEE {
        uuid id PK
        uuid businessId FK "indexed"
        string name
        string lastName
        string phone "nullable"
        string email "nullable"
        uuid userId "logical FK -> backend user.profile.id"
        instant createdAt
        bool businessPermissionView "default 0"
        bool businessPermissionUpdate "default 0"
        bool businessPermissionDelete "default 0"
        bool employeesPermissionView "default 0"
        bool employeesPermissionUpdate "default 0"
        bool employeesPermissionDelete "default 0"
        bool clientsPermissionView "default 0"
        bool clientsPermissionUpdate "default 0"
        bool clientsPermissionDelete "default 0"
        bool servicesPermissionView "default 0"
        bool servicesPermissionUpdate "default 0"
        bool servicesPermissionDelete "default 0"
        bool appointmentsPermissionView "default 0"
        bool appointmentsPermissionUpdate "default 0"
        bool appointmentsPermissionDelete "default 0"
        instant suspendedAt "nullable, null = active"
        string label "nullable, the employee's role, e.g. Senior stylist"
        string scheduleFollowing "default OWN; ScheduleFollowing.name: OWN, WORKING_WEEK or FULL"
    }

    EMPLOYEE_DAY_SCHEDULE {
        uuid employeeId PK,FK
        string dayOfWeek PK
        bool isActive
    }

    EMPLOYEE_WORKING_TIME {
        uuid employeeId PK,FK
        string dayOfWeek PK
        string from PK
        string to PK
    }

    EMPLOYEE_DAY_OFF {
        uuid employeeId PK,FK
        string start PK
        string end PK
    }

    EMPLOYEE_EXTRA_WORK_DAY {
        uuid employeeId PK,FK "indexed"
        string date PK
        string from PK
        string to PK
    }

    EMPLOYEE_SERVICE_SNAPSHOT {
        uuid employeeId PK,FK
        uuid id PK "logical FK -> service.id (not enforced)"
        uuid businessId
        uuid groupId "logical FK -> service_group.id"
        uuid groupBusinessId
        string groupName
        instant groupCreatedAt
        string name
        duration duration
        string priceCurrency
        long priceValue
        bool isAvailable
        instant createdAt
    }

    EMPLOYEE_INVITATION {
        uuid id PK
        uuid businessId FK "indexed"
        uuid invitedBy "logical FK -> backend user.profile.id"
        string code "nullable; plaintext only right after creation, null once processed"
        string status "EmployeeInvitationStatus.name"
        instant createdAt
    }
```

`employee_service_snapshot` is a full copy of the service **and** its group. It deliberately has no foreign key
to `service`, so employees can be cached before services are, or without them.

The `*Permission*` columns flatten the employee's `BusinessPermissions` (view/update/delete per resource), in
the same way as the permission columns on `business`. `suspendedAt` is the moment the owner suspended the
employee, or `null` while the employee is active (`Employee.isSuspended`). `label` is the role the business gives
the employee ("Senior stylist"), at most 100 characters, or `null` when none is set. `scheduleFollowing`
is what the employee takes from the business schedule (`ScheduleFollowing`): `OWN` nothing, `WORKING_WEEK` the weekly
hours, `FULL` the weekly hours, days off and extra working days. The backend keeps the followed parts equal to the
business's, and [Update business](../operations/business/update-business.md) refreshes the employees after a schedule
change so the cached copies follow, also offline. The owner starts with `FULL`, an invited employee with `OWN`; a value
the app does not know reads as `OWN`.

`employee_extra_work_day` holds the employee's extra working days (`WorkingSchedule.extraWorkDays`), one row per time
range of a date, grouped by `date` when read. A `WORKING_WEEK` follower keeps its own rows; a `FULL` follower holds
the business's. [Observe staff schedules](../operations/business/observe-staff-schedules.md) and [Add extra work days to
followers](../operations/business/add-extra-work-days-to-followers.md) read them through `GetEmployees.flow()`.

- Written by: [Get employees](../operations/employees/get-employees.md) `refresh()` (`upsertAllWithChildren`),
  [Update employee](../operations/employees/update-employee.md) and
  [Set employee suspension](../operations/employees/set-employee-suspension.md) (both upsert the returned employee),
  [Save service providers](../operations/employees/save-service-providers.md) (upserts the cached employees whose
  services change after a service is created or edited with employees),
  [Get employee](../operations/employees/get-employee.md) `refresh()` (upserts the fetched employee, deletes it on 404) and
  [Get employee invitations](../operations/employees/get-employee-invitations.md) `refresh()`.
  [Create](../operations/employees/create-employee-invitation.md) and [Revoke invitation](../operations/employees/revoke-employee-invitation.md)
  do not write to the database. The invitation cache only catches up on the next `refresh()`.
- Read by id: [Get employee](../operations/employees/get-employee.md) `flow()` (`employeeDao.observeEmployee`).
- Sync markers: `employees_prefs` and `employee_invitations_prefs` / `last_synced_at_<businessId>`.
- Cleared on logout: yes.
- Migration notes: 11 → 12 dropped `employee_invitation.email` (`DeleteEmployeeInvitationEmail` spec).
  14 → 15 added the 15 `employee.*Permission*` columns (auto-migration, all `DEFAULT 0`).
  16 → 17 added the nullable `employee.suspendedAt` column (auto-migration).
  30 → 31 added the nullable `employee.label` column (auto-migration).
  42 → 43 added `employee.followsBusinessSchedule` (auto-migration, `DEFAULT 0`; the next refresh fills it).
  43 → 44 replaced it with `employee.scheduleFollowing` (`EmployeeScheduleFollowingMigration`: `WORKING_WEEK` where the
  flag was `1`, otherwise `OWN`; the next refresh brings `FULL`).
  44 → 45 added `employee_extra_work_day` (auto-migration).

## Bookable employees (`ClientDatabase` only)

The people a client can book at a business, as `GET /api/business/{businessId}/employee/bookable` returns them:
name, the services they provide and their schedule, without contacts or permissions. Only the client web app
keeps them (`bookableEmployeeDao` is in `ClientDaos` alone), written by `CommonBookableEmployeeDataSource`.

```mermaid
erDiagram
    BUSINESS ||--o{ BOOKABLE_EMPLOYEE : "can be booked with (CASCADE)"
    BOOKABLE_EMPLOYEE ||--o{ BOOKABLE_EMPLOYEE_SERVICE : "provides (CASCADE)"
    BOOKABLE_EMPLOYEE ||--o{ BOOKABLE_EMPLOYEE_DAY_SCHEDULE : "has (CASCADE)"
    BOOKABLE_EMPLOYEE ||--o{ BOOKABLE_EMPLOYEE_WORKING_TIME : "has (CASCADE)"
    BOOKABLE_EMPLOYEE ||--o{ BOOKABLE_EMPLOYEE_DAY_OFF : "has (CASCADE)"
    BOOKABLE_EMPLOYEE ||--o{ BOOKABLE_EMPLOYEE_EXTRA_WORK_DAY : "has (CASCADE)"

    BUSINESS {
        uuid id PK
    }

    BOOKABLE_EMPLOYEE {
        uuid id PK
        uuid businessId FK "indexed"
        string name
        string lastName
        int position "index in the backend's list, the order flow() emits"
        string label "nullable, the role shown under the name on the specialist step"
    }

    BOOKABLE_EMPLOYEE_SERVICE {
        uuid employeeId PK,FK
        uuid id PK "logical FK -> service.id (not enforced)"
        uuid businessId
        uuid groupId "logical FK -> service_group.id"
        uuid groupBusinessId
        string groupName
        instant groupCreatedAt
        string name
        duration duration
        string priceCurrency
        long priceValue
        bool isAvailable
        instant createdAt
    }

    BOOKABLE_EMPLOYEE_DAY_SCHEDULE {
        uuid employeeId PK,FK
        string dayOfWeek PK
        bool isActive
    }

    BOOKABLE_EMPLOYEE_WORKING_TIME {
        uuid employeeId PK,FK
        string dayOfWeek PK
        string from PK
        string to PK
    }

    BOOKABLE_EMPLOYEE_DAY_OFF {
        uuid employeeId PK,FK
        string start PK
        string end PK
    }

    BOOKABLE_EMPLOYEE_EXTRA_WORK_DAY {
        uuid employeeId PK,FK "indexed"
        string date PK
        string from PK
        string to PK
    }
```

- Written by: [Get bookable employees](../operations/employees/get-bookable-employees.md) `refresh()`
  (`replaceForBusiness`: deletes the business's rows, cascading to the child tables, and inserts the fetched list
  in one transaction).
- Read by: `observeEmployees(businessId)`, ordered by `position`.
- No sync marker: the specialist step treats an empty emission as "not loaded yet" until its first refresh finishes.
- Cleared on logout: yes (`bookableEmployeeDao.clear()`).
- Migration notes: added to `ClientDatabase` by the 4 → 5 auto-migration. The 8 → 9 auto-migration added the
  nullable `bookable_employee.label` column. The 15 → 16 auto-migration added `bookable_employee_extra_work_day`
  (the specialist's extra working days, kept with the schedule; free times still come from the backend).
