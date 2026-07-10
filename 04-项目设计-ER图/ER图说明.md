# 医院自助挂号系统 - ER图说明

## 一、ER图概述

本系统采用关系型数据库设计，包含7张核心数据表，涵盖用户管理、角色权限、科室医生、排班管理和挂号记录等业务模块。以下是完整的实体-关系图设计。

## 二、ER图设计

```mermaid
erDiagram
    SYS_USER ||--o{ SYS_USER_ROLE : ""
    SYS_ROLE ||--o{ SYS_USER_ROLE : ""
    HOSPITAL_DEPARTMENT ||--o{ HOSPITAL_DOCTOR : ""
    HOSPITAL_DOCTOR ||--o{ SCHEDULE_INFO : ""
    SCHEDULE_INFO ||--o{ REGISTRATION_RECORD : ""
    SYS_USER ||--o{ REGISTRATION_RECORD : ""
    
    SYS_USER {
        bigint id PK "用户ID"
        varchar username UK "用户名"
        varchar password "密码(BCrypt)"
        varchar real_name "真实姓名"
        varchar phone "手机号"
        varchar email "邮箱"
        tinyint status "状态"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
    
    SYS_ROLE {
        bigint id PK "角色ID"
        varchar role_name UK "角色名称"
        varchar role_code UK "角色编码"
        varchar description "角色描述"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
    
    SYS_USER_ROLE {
        bigint id PK "主键ID"
        bigint user_id FK "用户ID"
        bigint role_id FK "角色ID"
    }
    
    HOSPITAL_DEPARTMENT {
        bigint id PK "科室ID"
        varchar department_name UK "科室名称"
        varchar description "科室描述"
        tinyint status "状态"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
    
    HOSPITAL_DOCTOR {
        bigint id PK "医生ID"
        bigint department_id FK "科室ID"
        varchar doctor_name "医生姓名"
        varchar title "职称"
        varchar phone "联系电话"
        varchar description "医生简介"
        tinyint status "状态"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
    
    SCHEDULE_INFO {
        bigint id PK "排班ID"
        bigint doctor_id FK "医生ID"
        bigint department_id FK "科室ID"
        date schedule_date "排班日期"
        time start_time "开始时间"
        time end_time "结束时间"
        int total_slots "总号源数"
        int available_slots "可用号源数"
        tinyint status "状态"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
    
    REGISTRATION_RECORD {
        bigint id PK "挂号记录ID"
        bigint user_id FK "用户ID"
        bigint schedule_id FK "排班ID"
        bigint doctor_id FK "医生ID"
        bigint department_id FK "科室ID"
        datetime registration_time "挂号时间"
        tinyint status "状态"
        int serial_number "就诊序号"
        datetime created_time "创建时间"
        datetime updated_time "更新时间"
        tinyint deleted "逻辑删除"
    }
```

## 三、实体详细说明

### 3.1 用户实体（SYS_USER）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户唯一标识 |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 登录用户名，唯一 |
| password | VARCHAR(255) | NOT NULL | 密码，使用BCrypt加密存储 |
| real_name | VARCHAR(50) | NOT NULL | 用户真实姓名 |
| phone | VARCHAR(20) | NULL | 手机号码 |
| email | VARCHAR(100) | NULL | 电子邮箱 |
| status | TINYINT | DEFAULT 1 | 状态：0-禁用，1-启用 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

### 3.2 角色实体（SYS_ROLE）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 角色唯一标识 |
| role_name | VARCHAR(50) | NOT NULL, UNIQUE | 角色名称 |
| role_code | VARCHAR(50) | NOT NULL, UNIQUE | 角色编码（如ADMIN、PATIENT） |
| description | VARCHAR(255) | NULL | 角色描述说明 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

### 3.3 用户角色关联实体（SYS_USER_ROLE）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | FOREIGN KEY | 关联用户表ID |
| role_id | BIGINT | FOREIGN KEY | 关联角色表ID |

### 3.4 科室实体（HOSPITAL_DEPARTMENT）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 科室唯一标识 |
| department_name | VARCHAR(100) | NOT NULL, UNIQUE | 科室名称 |
| description | VARCHAR(500) | NULL | 科室描述信息 |
| status | TINYINT | DEFAULT 1 | 状态：0-禁用，1-启用 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

### 3.5 医生实体（HOSPITAL_DOCTOR）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 医生唯一标识 |
| department_id | BIGINT | FOREIGN KEY, NOT NULL | 所属科室ID |
| doctor_name | VARCHAR(50) | NOT NULL | 医生姓名 |
| title | VARCHAR(50) | NULL | 职称（主任医师、副主任医师等） |
| phone | VARCHAR(20) | NULL | 联系电话 |
| description | VARCHAR(500) | NULL | 医生简介 |
| status | TINYINT | DEFAULT 1 | 状态：0-禁用，1-启用 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

### 3.6 排班实体（SCHEDULE_INFO）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 排班唯一标识 |
| doctor_id | BIGINT | FOREIGN KEY, NOT NULL | 医生ID |
| department_id | BIGINT | FOREIGN KEY, NOT NULL | 科室ID |
| schedule_date | DATE | NOT NULL | 排班日期 |
| start_time | TIME | NOT NULL | 开始时间 |
| end_time | TIME | NOT NULL | 结束时间 |
| total_slots | INT | NOT NULL | 总号源数量 |
| available_slots | INT | NOT NULL | 可用号源数量 |
| status | TINYINT | DEFAULT 1 | 状态：0-禁用，1-启用 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

### 3.7 挂号记录实体（REGISTRATION_RECORD）

| 字段名 | 类型 | 约束 | 说明 |
| :--- | :--- | :--- | :--- |
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 挂号记录唯一标识 |
| user_id | BIGINT | FOREIGN KEY, NOT NULL | 用户ID |
| schedule_id | BIGINT | FOREIGN KEY, NOT NULL | 排班ID |
| doctor_id | BIGINT | FOREIGN KEY, NOT NULL | 医生ID |
| department_id | BIGINT | FOREIGN KEY, NOT NULL | 科室ID |
| registration_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 挂号时间 |
| status | TINYINT | DEFAULT 1 | 状态：0-已取消，1-已挂号，2-已就诊 |
| serial_number | INT | NULL | 就诊序号 |
| created_time | DATETIME | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_time | DATETIME | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |
| deleted | TINYINT | DEFAULT 0 | 逻辑删除标记 |

## 四、关系说明

### 4.1 用户与角色关系
- **关系类型**：多对多（N:M）
- **说明**：一个用户可以拥有多个角色，一个角色可以被多个用户拥有
- **实现方式**：通过中间表 `sys_user_role` 实现关联

### 4.2 科室与医生关系
- **关系类型**：一对多（1:N）
- **说明**：一个科室可以有多个医生，一个医生只能属于一个科室
- **外键**：`hospital_doctor.department_id` 引用 `hospital_department.id`

### 4.3 医生与排班关系
- **关系类型**：一对多（1:N）
- **说明**：一个医生可以有多个排班记录，一个排班记录只属于一个医生
- **外键**：`schedule_info.doctor_id` 引用 `hospital_doctor.id`

### 4.4 排班与挂号记录关系
- **关系类型**：一对多（1:N）
- **说明**：一个排班可以被多个用户挂号，一个挂号记录只对应一个排班
- **外键**：`registration_record.schedule_id` 引用 `schedule_info.id`

### 4.5 用户与挂号记录关系
- **关系类型**：一对多（1:N）
- **说明**：一个用户可以有多个挂号记录，一个挂号记录只属于一个用户
- **外键**：`registration_record.user_id` 引用 `sys_user.id`

## 五、索引设计

### 5.1 主键索引
| 表名 | 字段 | 类型 |
| :--- | :--- | :--- |
| sys_user | id | PRIMARY KEY |
| sys_role | id | PRIMARY KEY |
| sys_user_role | id | PRIMARY KEY |
| hospital_department | id | PRIMARY KEY |
| hospital_doctor | id | PRIMARY KEY |
| schedule_info | id | PRIMARY KEY |
| registration_record | id | PRIMARY KEY |

### 5.2 唯一索引
| 表名 | 字段 | 类型 |
| :--- | :--- | :--- |
| sys_user | username | UNIQUE |
| sys_role | role_name | UNIQUE |
| sys_role | role_code | UNIQUE |
| hospital_department | department_name | UNIQUE |

### 5.3 普通索引
| 表名 | 字段 | 说明 |
| :--- | :--- | :--- |
| sys_user | phone | 手机号查询 |
| hospital_doctor | department_id | 按科室查询医生 |
| schedule_info | doctor_id | 按医生查询排班 |
| schedule_info | department_id | 按科室查询排班 |
| schedule_info | schedule_date | 按日期查询排班 |
| registration_record | user_id | 按用户查询挂号记录 |
| registration_record | doctor_id | 按医生查询挂号记录 |
| registration_record | status | 按状态查询挂号记录 |

## 六、数据字典

### 6.1 状态码说明

| 状态码 | 说明 | 适用表 |
| :--- | :--- | :--- |
| 0 | 禁用/已取消 | sys_user, hospital_department, hospital_doctor, schedule_info, registration_record |
| 1 | 启用/已挂号 | sys_user, hospital_department, hospital_doctor, schedule_info, registration_record |
| 2 | 已就诊 | registration_record |

### 6.2 角色编码说明

| 编码 | 说明 |
| :--- | :--- |
| ADMIN | 管理员 |
| PATIENT | 患者 |
| DOCTOR | 医生 |

## 七、ER图结构关系图

```mermaid
graph LR
    A[用户表\nSYS_USER] -->|N:M| B[用户角色表\nSYS_USER_ROLE]
    C[角色表\nSYS_ROLE] -->|N:M| B
    D[科室表\nHOSPITAL_DEPARTMENT] -->|1:N| E[医生表\nHOSPITAL_DOCTOR]
    E -->|1:N| F[排班表\nSCHEDULE_INFO]
    F -->|1:N| G[挂号记录表\nREGISTRATION_RECORD]
    A -->|1:N| G
    
    style A fill:#f9f,stroke:#333,stroke-width:2px
    style C fill:#f9f,stroke:#333,stroke-width:2px
    style D fill:#bbf,stroke:#333,stroke-width:2px
    style E fill:#bbf,stroke:#333,stroke-width:2px
    style F fill:#bfb,stroke:#333,stroke-width:2px
    style G fill:#bfb,stroke:#333,stroke-width:2px
    style B fill:#ffb,stroke:#333,stroke-width:2px
```

## 八、数据库表关系总结

| 关系编号 | 关系描述 | 源表 | 目标表 | 关系类型 |
| :--- | :--- | :--- | :--- | :--- |
| R1 | 用户-角色 | sys_user | sys_role | N:M（通过sys_user_role） |
| R2 | 科室-医生 | hospital_department | hospital_doctor | 1:N |
| R3 | 医生-排班 | hospital_doctor | schedule_info | 1:N |
| R4 | 排班-挂号记录 | schedule_info | registration_record | 1:N |
| R5 | 用户-挂号记录 | sys_user | registration_record | 1:N |