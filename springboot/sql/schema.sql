CREATE DATABASE IF NOT EXISTS cooperate
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cooperate;

CREATE TABLE IF NOT EXISTS sys_user (
    id INT NOT NULL AUTO_INCREMENT COMMENT '主键',
    account VARCHAR(64) NOT NULL COMMENT '登录账号',
    password VARCHAR(255) NOT NULL COMMENT '登录密码',
    real_name VARCHAR(64) DEFAULT NULL COMMENT '真实姓名',
    enterprise_name VARCHAR(128) DEFAULT NULL COMMENT '所属组织',
    role INT NOT NULL DEFAULT 0 COMMENT '角色：0 普通用户，1 管理员',
    create_time VARCHAR(32) DEFAULT NULL COMMENT '创建时间',
    update_time VARCHAR(32) DEFAULT NULL COMMENT '更新时间',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS department (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    department_code VARCHAR(32) NOT NULL COMMENT '部门编码',
    name VARCHAR(64) NOT NULL COMMENT '部门名称',
    manager VARCHAR(64) DEFAULT NULL COMMENT '部门经理',
    phone VARCHAR(32) DEFAULT NULL COMMENT '联系电话',
    description VARCHAR(500) DEFAULT NULL COMMENT '部门职责',
    status VARCHAR(16) NOT NULL DEFAULT '启用' COMMENT '部门状态',
    create_time VARCHAR(32) DEFAULT NULL,
    update_time VARCHAR(32) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_department_code (department_code),
    UNIQUE KEY uk_department_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

CREATE TABLE IF NOT EXISTS employee (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    employee_no VARCHAR(32) NOT NULL COMMENT '工号',
    name VARCHAR(64) NOT NULL COMMENT '姓名',
    gender VARCHAR(8) DEFAULT NULL COMMENT '性别',
    age INT DEFAULT NULL COMMENT '年龄',
    status VARCHAR(16) NOT NULL DEFAULT '在职' COMMENT '在职状态',
    department_id BIGINT NOT NULL COMMENT '所属部门',
    performance_score INT NOT NULL DEFAULT 80 COMMENT '绩效评分',
    personality VARCHAR(255) DEFAULT NULL COMMENT '性格特点',
    hobbies VARCHAR(255) DEFAULT NULL COMMENT '个人爱好',
    phone VARCHAR(32) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(128) DEFAULT NULL COMMENT '电子邮箱',
    hire_date DATE DEFAULT NULL COMMENT '入职时间',
    create_time VARCHAR(32) DEFAULT NULL,
    update_time VARCHAR(32) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_no (employee_no),
    KEY idx_employee_department (department_id),
    CONSTRAINT fk_employee_department
        FOREIGN KEY (department_id) REFERENCES department (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='员工表';

CREATE TABLE IF NOT EXISTS salary_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    employee_id BIGINT NOT NULL COMMENT '员工编号',
    base_salary DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '基本工资',
    bonus DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '奖金',
    allowance DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '补贴',
    social_security DECIMAL(12, 2) NOT NULL DEFAULT 0 COMMENT '社保公积金扣款',
    pay_month VARCHAR(7) NOT NULL COMMENT '薪资月份 yyyy-MM',
    pay_date DATE DEFAULT NULL COMMENT '发放日期',
    status VARCHAR(16) NOT NULL DEFAULT '待发放' COMMENT '发放状态',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time VARCHAR(32) DEFAULT NULL,
    update_time VARCHAR(32) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_salary_employee_month (employee_id, pay_month),
    KEY idx_salary_month (pay_month),
    CONSTRAINT fk_salary_employee
        FOREIGN KEY (employee_id) REFERENCES employee (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='薪资记录表';

CREATE TABLE IF NOT EXISTS attendance_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    employee_id BIGINT NOT NULL COMMENT '员工编号',
    attendance_date DATE NOT NULL COMMENT '考勤日期',
    check_in TIME DEFAULT NULL COMMENT '签到时间',
    check_out TIME DEFAULT NULL COMMENT '签退时间',
    status VARCHAR(16) NOT NULL DEFAULT '正常' COMMENT '考勤状态',
    overtime_hours DECIMAL(5, 1) NOT NULL DEFAULT 0 COMMENT '加班时长',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    create_time VARCHAR(32) DEFAULT NULL,
    update_time VARCHAR(32) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_attendance_employee_date (employee_id, attendance_date),
    KEY idx_attendance_date (attendance_date),
    CONSTRAINT fk_attendance_employee
        FOREIGN KEY (employee_id) REFERENCES employee (id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考勤记录表';

INSERT INTO sys_user
    (account, password, real_name, enterprise_name, role, create_time, update_time)
VALUES
    ('test', 'ecd71870d1963316a97e3ac3408c9835ad8cf0f3c1bc703527c30265534f75ae',
     '测试管理员', '人事管理系统', 1,
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')),
    ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
     '系统管理员', '人事管理系统', 0,
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')),
    ('staff', '10176e7b7b24d317acfcf8d2064cfd2f24e154f7b5a96603077d5ef813d6a6b6',
     '普通员工', '人事管理系统', 0,
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'))
ON DUPLICATE KEY UPDATE
    password = VALUES(password),
    real_name = VALUES(real_name),
    enterprise_name = VALUES(enterprise_name),
    role = VALUES(role);

UPDATE sys_user SET role = CASE WHEN account = 'test' THEN 1 ELSE 0 END;

INSERT INTO department
    (department_code, name, manager, phone, description, status, create_time, update_time)
VALUES
    ('D001', '产品研发部', '李晨', '021-60001001', '负责产品规划、技术研发与交付质量。', '启用',
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')),
    ('D002', '市场运营部', '王蕾', '021-60001002', '负责品牌传播、市场活动与用户增长。', '启用',
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')),
    ('D003', '客户成功部', '周明', '021-60001003', '负责客户服务、续约运营与满意度提升。', '启用',
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')),
    ('D004', '人力资源部', '陈静', '021-60001004', '负责招聘、组织发展、绩效与员工关系。', '启用',
     DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'))
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO employee
    (employee_no, name, gender, age, status, department_id, performance_score,
     personality, hobbies, phone, email, hire_date, create_time, update_time)
SELECT seed.employee_no, seed.name, seed.gender, seed.age, seed.status, d.id,
       seed.performance_score, seed.personality, seed.hobbies, seed.phone,
       seed.email, seed.hire_date, DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'),
       DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')
FROM (
    SELECT 'E1001' employee_no, '林晓' name, '女' gender, 28 age, '在职' status,
           'D001' department_code, 92 performance_score, 'ENFJ，善于协调沟通' personality,
           '产品设计、徒步' hobbies, '13800001001' phone, 'linxiao@example.com' email,
           '2022-03-14' hire_date
    UNION ALL SELECT 'E1002', '张航', '男', 31, '在职', 'D001', 88,
           'INTJ，逻辑清晰、专注', '编程、摄影', '13800001002', 'zhanghang@example.com', '2021-08-09'
    UNION ALL SELECT 'E1003', '王悦', '女', 27, '在职', 'D002', 86,
           'ESFJ，热情外向、乐于协助', '内容创作、羽毛球', '13800001003', 'wangyue@example.com', '2023-01-05'
    UNION ALL SELECT 'E1004', '刘洋', '男', 34, '在职', 'D002', 81,
           'ISTP，理性务实', '数据分析、骑行', '13800001004', 'liuyang@example.com', '2020-11-18'
    UNION ALL SELECT 'E1005', '赵宁', '女', 30, '在职', 'D003', 90,
           'ENFP，积极主动、富有感染力', '客户沟通、旅行', '13800001005', 'zhaoning@example.com', '2022-06-20'
    UNION ALL SELECT 'E1006', '周岚', '女', 26, '试用', 'D003', 84,
           'ISFJ，细致耐心', '客户研究、烘焙', '13800001006', 'zhoulan@example.com', '2026-09-01'
    UNION ALL SELECT 'E1007', '孙哲', '男', 29, '在职', 'D004', 79,
           'INTP，善于分析、独立思考', '招聘、阅读', '13800001007', 'sunzhe@example.com', '2023-04-17'
    UNION ALL SELECT 'E1008', '何雨', '女', 25, '试用', 'D001', 83,
           'ENFP，想象力丰富', '视觉设计、音乐', '13800001008', 'heyu@example.com', '2026-10-12'
    UNION ALL SELECT 'E1009', '陈澄', '男', 32, '在职', 'D002', 85,
           'ENTJ，目标明确、行动力强', '行业研究、跑步', '13800001009', 'chencheng@example.com', '2021-05-24'
    UNION ALL SELECT 'E1010', '许晴', '女', 24, '试用', 'D003', 82,
           'ESFP，亲和开朗', '客户沟通、摄影', '13800001010', 'xuqing@example.com', '2026-10-08'
    UNION ALL SELECT 'E1011', '郭森', '男', 36, '在职', 'D004', 87,
           'ISTJ，稳健负责', '组织培训、棋类', '13800001011', 'guosen@example.com', '2019-09-16'
    UNION ALL SELECT 'E1012', '夏禾', '女', 29, '在职', 'D001', 89,
           'INFJ，洞察细致', '插画、阅读', '13800001012', 'xiahe@example.com', '2022-12-05'
) seed
JOIN department d ON d.department_code = seed.department_code
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO salary_record
    (employee_id, base_salary, bonus, allowance, social_security, pay_month, pay_date,
     status, remark, create_time, update_time)
SELECT e.id, seed.base_salary, seed.bonus, seed.allowance, seed.social_security,
       '2026-11', '2026-11-30', '已发放', '月度薪资',
       DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'), DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')
FROM (
    SELECT 'E1001' employee_no, 18500 base_salary, 2600 bonus, 1200 allowance, 3200 social_security
    UNION ALL SELECT 'E1002', 16800, 1800, 1000, 2900
    UNION ALL SELECT 'E1003', 13500, 1600, 800, 2300
    UNION ALL SELECT 'E1004', 14200, 1000, 900, 2500
    UNION ALL SELECT 'E1005', 15200, 2200, 1000, 2700
    UNION ALL SELECT 'E1006', 9800, 800, 600, 1700
    UNION ALL SELECT 'E1007', 12600, 900, 700, 2100
    UNION ALL SELECT 'E1008', 9500, 600, 600, 1600
    UNION ALL SELECT 'E1009', 14800, 1500, 900, 2600
    UNION ALL SELECT 'E1010', 9200, 500, 600, 1500
    UNION ALL SELECT 'E1011', 13200, 1200, 800, 2200
    UNION ALL SELECT 'E1012', 15500, 1700, 900, 2800
) seed
JOIN employee e ON e.employee_no = seed.employee_no
ON DUPLICATE KEY UPDATE base_salary = VALUES(base_salary), bonus = VALUES(bonus);

INSERT INTO attendance_record
    (employee_id, attendance_date, check_in, check_out, status, overtime_hours,
     remark, create_time, update_time)
SELECT e.id,
       DATE_SUB('2026-11-30', INTERVAL days.day_index DAY),
       IF(MOD(e.id + days.day_index, 7) = 0, '09:12:00', '08:55:00'),
       IF(MOD(e.id + days.day_index, 3) = 0, '19:30:00', '18:05:00'),
       CASE
           WHEN MOD(e.id + days.day_index, 13) = 0 THEN '请假'
           WHEN MOD(e.id + days.day_index, 7) = 0 THEN '迟到'
           ELSE '正常'
       END,
       IF(MOD(e.id + days.day_index, 3) = 0, 1.5, 0),
       '示例考勤数据',
       DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s'),
       DATE_FORMAT(NOW(), '%Y-%m-%d %H:%i:%s')
FROM employee e
CROSS JOIN (
    SELECT 0 day_index
    UNION ALL SELECT 1
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
    UNION ALL SELECT 6
) days
WHERE e.status IN ('在职', '试用')
ON DUPLICATE KEY UPDATE status = VALUES(status), overtime_hours = VALUES(overtime_hours);
