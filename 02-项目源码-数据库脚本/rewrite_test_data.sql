-- ============================================================
-- 医院自助挂号系统 - 测试数据完整重写脚本
-- 生成时间: 2026-06-12
-- 用途: 清理脏数据，重建干净、连续、关联正确的测试数据
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;
SET NAMES utf8mb4;

-- ============================================================
-- 第一步：清空所有业务表（按依赖顺序）
-- ============================================================
TRUNCATE TABLE registration_queue;
TRUNCATE TABLE registration_record;
TRUNCATE TABLE schedule_info;
TRUNCATE TABLE hospital_dept_link;
TRUNCATE TABLE hospital_doctor;
TRUNCATE TABLE hospital_department;
TRUNCATE TABLE hospital_info;
DELETE FROM sys_user WHERE id > 0;

-- ============================================================
-- 第二步：基础表 - 用户 (2个核心 + 9个挂号患者)
-- 密码均为 123456, BCrypt加密
-- ============================================================
INSERT INTO sys_user (id, username, password, real_name, phone, email, id_card, address, status, user_type, created_time) VALUES
(1, 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '系统管理员', '13800000001', 'admin@hospital.com',   '110101199001010011', '北京市东城区东单三条1号',       1, 'admin',   '2026-06-01 08:00:00'),
(2, 'patient','$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '李明',       '13800000009', 'liming@example.com',  '320102199203154512', '江苏省南京市鼓楼区中山路305号', 1, 'patient', '2026-06-01 08:00:00'),
(3, 'user01', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '王芳',       '13900000001', 'wangfang@example.com', '440103198807124826', '广东省广州市越秀区环市东路238号', 1, 'patient', '2026-06-02 09:00:00'),
(4, 'user02', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '张伟',       '13900000002', 'zhangwei@example.com', '110108199105152317', '北京市海淀区中关村大街15号',     1, 'patient', '2026-06-02 09:00:00'),
(5, 'user03', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '刘洋',       '13900000003', 'liuyang@example.com', '310115199308212419', '上海市浦东新区张江高科技园区6号', 1, 'patient', '2026-06-03 10:00:00'),
(6, 'user04', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '陈静',       '13900000004', 'chenjing@example.com','510107199412093520', '成都市武侯区人民南路88号',       1, 'patient', '2026-06-03 10:00:00'),
(7, 'user05', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '赵强',       '13900000005', 'zhaoqiang@example.com','330102199605164231', '杭州市西湖区文三路200号',        1, 'patient', '2026-06-04 11:00:00'),
(8, 'user06', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '孙丽',       '13900000006', 'sunli@example.com',   '420106199707235628', '武汉市武昌区珞喻路1037号',       1, 'patient', '2026-06-04 11:00:00'),
(9, 'user07', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '周杰',       '13900000007', 'zhoujie@example.com', '440304198805098732', '深圳市南山区科技园南路12号',     1, 'patient', '2026-06-05 08:00:00'),
(10,'user08', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '吴敏',       '13900000008', 'wumin@example.com',   '500112199109127021', '重庆市渝北区新牌坊一路68号',     1, 'patient', '2026-06-05 08:00:00'),
(11,'user09', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjzqAKL9xL5jvMFVdNJHvGCgTq/VEq', '郑宇',       '13900000009', 'zhengyu@example.com', '210102199206308416', '沈阳市和平区三好街61号',         1, 'patient', '2026-06-05 08:00:00');

-- ============================================================
-- 第三步：基础表 - 医院 (5个)
-- ============================================================
INSERT INTO hospital_info (id, hospital_name, address, phone, description, hospital_level, region, status, created_time) VALUES
(1, '北京协和医院',     '北京市东城区东单三条53号',         '010-69156114', '中国医学科学院北京协和医院，集医疗、教学、科研于一体的大型三级甲等综合医院，全国疑难重症诊疗中心。', '三级甲等', '北京市东城区',   1, '2026-06-01 08:00:00'),
(2, '复旦大学附属华山医院','上海市静安区乌鲁木齐中路12号',    '021-52889999', '复旦大学附属华山医院创建于1907年，是国家卫健委委属医院，在神经外科、手外科、皮肤科等领域全国领先。', '三级甲等', '上海市静安区',   1, '2026-06-01 08:00:00'),
(3, '中山大学中山眼科中心','广州市越秀区先烈南路54号',       '020-87330000', '中山大学中山眼科中心是集眼科医疗、科研、教学、防盲治盲于一体的现代化眼科中心，国内眼科排名第一。', '三级甲等', '广州市越秀区',   1, '2026-06-01 08:00:00'),
(4, '四川大学华西医院',   '成都市武侯区国学巷37号',           '028-85422114', '四川大学华西医院是中国西部疑难危急重症诊疗中心，综合实力全国前二，多个专科全国领先。',    '三级甲等', '成都市武侯区',   1, '2026-06-01 08:00:00'),
(5, '武汉亚洲心脏病医院', '武汉市江汉区发展大道753号',        '027-65796888', '武汉亚洲心脏病医院是一家专注于心血管疾病诊疗的三级甲等心脏病专科医院，心外科手术量全国领先。', '三级甲等', '武汉市江汉区',   1, '2026-06-01 08:00:00');

-- ============================================================
-- 第四步：基础表 - 科室 (13个, id 1-13连续)
-- ============================================================
INSERT INTO hospital_department (id, department_name, description, status, created_time) VALUES
(1,  '内科',         '内科是临床医学的基础学科，主要诊治不需外科手术治疗的内部器官疾病，包括呼吸系统、消化系统、循环系统、泌尿系统、血液系统、内分泌系统等疾病的诊断和治疗。',                         1, '2026-06-01 08:00:00'),
(2,  '外科',         '外科是以手术切除、修补、重建为主要治疗手段的临床科室，涵盖普通外科、肝胆外科、胃肠外科、甲状腺外科、血管外科等，擅长各类常规及复杂手术治疗。',                               1, '2026-06-01 08:00:00'),
(3,  '儿科',         '儿科是专门诊治儿童疾病的科室，负责从新生儿到青春期儿童的身体健康问题，包括儿童生长发育评估、小儿常见病、多发病及疑难杂症的诊治与预防。',                                   1, '2026-06-01 08:00:00'),
(4,  '妇产科',       '妇产科是专门诊治女性生殖系统疾病及孕期保健的科室，分为妇科和产科两大方向，开展妇科肿瘤诊治、微创手术、围产期保健、分娩及产后康复等全方位服务。',                           1, '2026-06-01 08:00:00'),
(5,  '骨科',         '骨科是研究骨骼肌肉系统解剖、生理与病理的专科，诊治骨折、关节损伤、脊柱退行性变、骨肿瘤、运动损伤等疾病，开展关节置换、脊柱微创手术等。',                                 1, '2026-06-01 08:00:00'),
(6,  '眼科',         '眼科是专门诊治眼部疾病及视觉系统异常的科室，提供视力检查、验光配镜、白内障超乳手术、青光眼诊治、眼底病诊治、角膜移植等全方位眼科服务。',                                 1, '2026-06-01 08:00:00'),
(7,  '耳鼻喉科',     '耳鼻喉科（全称耳鼻咽喉头颈外科）是诊治耳、鼻、咽、喉及头颈部疾病的专科，包括中耳炎、鼻窦炎、扁桃体炎、声带息肉、头颈部肿瘤等内科和外科治疗。',                             1, '2026-06-01 08:00:00'),
(8,  '皮肤科',       '皮肤科是诊治皮肤及其附属器官（毛发、指甲）疾病的专科，涵盖湿疹、荨麻疹、银屑病、痤疮、色素性疾病及各类皮肤肿瘤的诊断治疗与医学美容服务。',                               1, '2026-06-01 08:00:00'),
(9,  '口腔科',       '口腔科是诊断和治疗口腔及颌面部疾病的专业科室，开展牙体牙髓治疗、牙周病诊治、口腔修复、口腔正畸、口腔种植、口腔颌面外科等全方位口腔医疗服务。',                             1, '2026-06-01 08:00:00'),
(10, '神经内科',     '神经内科是研究中枢和周围神经系统疾病的专科，诊治脑血管疾病（脑梗死、脑出血）、癫痫、帕金森病、阿尔茨海默病、头痛眩晕、周围神经病变及肌病等。',                           1, '2026-06-01 08:00:00'),
(11, '心血管内科',   '心血管内科专门研究和诊治心脏及血管系统疾病，包括冠心病、高血压、心律失常、心力衰竭、心肌病、先天性心脏病等，开展介入治疗、心脏起搏器植入等。',                           1, '2026-06-01 08:00:00'),
(12, '消化内科',     '消化内科是诊治消化系统疾病的科室，包括食管炎、胃炎、消化性溃疡、炎症性肠病、肝炎、肝硬化、胰腺炎、消化道肿瘤等，开展胃肠镜检查和内镜下治疗。',                             1, '2026-06-01 08:00:00'),
(13, '呼吸内科',     '呼吸内科是诊治呼吸系统疾病的科室，包括慢性阻塞性肺疾病、支气管哮喘、肺炎、肺结核、肺癌、间质性肺疾病、睡眠呼吸障碍等，开展肺功能检查及支气管镜诊疗。',                     1, '2026-06-01 08:00:00');

-- ============================================================
-- 第五步：医院-科室关联 (每个医院关联3-5个科室)
-- ============================================================
INSERT INTO hospital_dept_link (hospital_id, department_id) VALUES
-- 北京协和医院：内科、外科、妇产科、骨科、神经内科
(1, 1), (1, 2), (1, 4), (1, 5), (1, 10),
-- 复旦大学附属华山医院：内科、外科、皮肤科、神经内科、消化内科
(2, 1), (2, 2), (2, 8), (2, 10), (2, 12),
-- 中山大学中山眼科中心：眼科、外科(眼整形)、神经内科
(3, 6), (3, 2), (3, 10),
-- 四川大学华西医院：内科、外科、儿科、呼吸内科、心血管内科
(4, 1), (4, 2), (4, 3), (4, 13), (4, 11),
-- 武汉亚洲心脏病医院：心血管内科、内科、外科、儿科
(5, 11), (5, 1), (5, 2), (5, 3);

-- ============================================================
-- 第六步：医生数据 (15个医生, id 1-15连续)
-- ============================================================
INSERT INTO hospital_doctor (id, doctor_name, hospital_id, department_id, title, phone, description, status, created_time) VALUES
-- 北京协和医院 (hospital_id=1): 4个医生
(1,  '张伟明', 1, 1,  '主任医师',   '13810001001', '擅长内科常见病、多发病的诊治，尤其在心脑血管疾病和内分泌代谢疾病的临床诊疗方面有丰富经验。',        1, '2026-06-01 08:00:00'),
(2,  '李建华', 1, 2,  '副主任医师', '13810001002', '擅长肝胆外科及胃肠外科手术，尤其在腹腔镜微创手术方面技术精湛，完成各类腹腔镜手术逾千例。',              1, '2026-06-01 08:00:00'),
(3,  '王丽华', 1, 4,  '主任医师',   '13810001003', '擅长妇科肿瘤和妇科内分泌疾病的诊治，在宫腹腔镜联合手术及妇科恶性肿瘤规范化治疗方面经验丰富。',            1, '2026-06-01 08:00:00'),
(4,  '陈志强', 1, 10, '主治医师',   '13810001004', '擅长脑血管疾病、癫痫和帕金森病的诊断与治疗，在急性脑梗死溶栓治疗及神经介入方面有较深研究。',              1, '2026-06-01 08:00:00'),

-- 复旦大学附属华山医院 (hospital_id=2): 3个医生
(5,  '刘建国', 2, 8,  '主任医师',   '13920001005', '华山医院皮肤科资深专家，擅长银屑病、特应性皮炎、红斑狼疮等自身免疫性皮肤病的诊治，在皮肤病理诊断方面造诣深厚。',1, '2026-06-01 08:00:00'),
(6,  '赵国强', 2, 10, '副主任医师', '13920001006', '擅长神经内科常见病及疑难病诊治，尤其在脑血管病、认知障碍和睡眠障碍的诊疗方面具有丰富临床经验。',            1, '2026-06-01 08:00:00'),
(7,  '孙明辉', 2, 12, '主任医师',   '13920001007', '擅长消化系统疾病的内镜诊断与治疗，在早期消化道肿瘤筛查、ESD手术及ERCP技术方面处于国内先进水平。',          1, '2026-06-01 08:00:00'),

-- 中山大学中山眼科中心 (hospital_id=3): 2个医生
(8,  '周文博', 3, 6,  '主任医师',   '13030001008', '擅长白内障超声乳化联合人工晶体植入术、复杂眼外伤救治及玻璃体视网膜手术，年手术量超过2000台。',                1, '2026-06-01 08:00:00'),
(9,  '吴芳华', 3, 6,  '副主任医师', '13030001009', '擅长青光眼早期诊断与治疗、角膜病及眼表疾病诊治，在准分子激光角膜屈光手术及ICL植入术方面经验丰富。',            1, '2026-06-01 08:00:00'),

-- 四川大学华西医院 (hospital_id=4): 4个医生
(10, '郑伟华', 4, 1,  '主任医师',   '13840001010', '擅长内科疑难危重症的诊治，尤其在呼吸系统感染、急性呼吸窘迫综合征及多器官功能衰竭的综合救治方面积累了丰富经验。', 1, '2026-06-01 08:00:00'),
(11, '钱学军', 4, 2,  '副主任医师', '13840001011', '擅长普外科及创伤外科手术，在复杂创伤救治、急腹症手术及外科危重症监护治疗方面具有丰富临床经验。',                1, '2026-06-01 08:00:00'),
(12, '冯丽梅', 4, 13, '主治医师',   '13840001012', '擅长呼吸内科常见病及多发病诊治，在支气管哮喘规范化治疗、COPD管理及戒烟干预方面有深入研究。',                  1, '2026-06-01 08:00:00'),
(13, '黄建平', 4, 11, '主任医师',   '13840001013', '擅长心血管疾病的介入诊断与治疗，在冠心病支架植入、先心病封堵及心律失常射频消融方面技术领先。',                  1, '2026-06-01 08:00:00'),

-- 武汉亚洲心脏病医院 (hospital_id=5): 2个医生
(14, '韩雪峰', 5, 11, '主任医师',   '13550001014', '擅长复杂先天性心脏病外科手术、冠状动脉搭桥术及心脏瓣膜置换/成形术，在微创心脏外科及杂交手术方面开创多项新技术。',   1, '2026-06-01 08:00:00'),
(15, '蒋春梅', 5, 1,  '副主任医师', '13550001015', '擅长心血管疾病的非手术诊疗，在高血压精准管理、心力衰竭规范化治疗及心脏康复方面经验丰富。',                      1, '2026-06-01 08:00:00');

-- ============================================================
-- 第七步：排班数据
-- 每个医生创建未来5天排班（每日上午+下午）
-- 上午 08:00-12:00 = 8个号源；下午 13:00-17:00 = 8个号源
-- 共 15医生 × 5天 × 2时段 = 150条排班
-- ============================================================
INSERT INTO schedule_info (doctor_id, department_id, hospital_id, schedule_date, start_time, end_time, total_slots, available_slots, status, created_time)
SELECT
  d.id AS doctor_id,
  d.department_id,
  d.hospital_id,
  DATE_ADD('2026-06-13', INTERVAL day_offset DAY) AS schedule_date,
  CASE WHEN period = 'AM' THEN '08:00:00' ELSE '13:00:00' END AS start_time,
  CASE WHEN period = 'AM' THEN '12:00:00' ELSE '17:00:00' END AS end_time,
  8 AS total_slots,
  8 AS available_slots,
  1 AS status,
  NOW() AS created_time
FROM hospital_doctor d
CROSS JOIN (SELECT 0 AS day_offset UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4) days
CROSS JOIN (SELECT 'AM' AS period UNION SELECT 'PM') periods
WHERE d.status = 1
ORDER BY d.id, schedule_date, period;

-- ============================================================
-- 第八步：挂号记录数据
-- 为每个患者(user 2-11)创建2-4条不同状态的挂号记录
-- 使用已创建的排班(schedule_info)
-- 使用患者真实姓名
-- 状态: 1=已预约, 2=已签到, 3=已完成, 4=已取消
-- ============================================================

-- 获取排班ID的辅助变量（基于上面INSERT后连续ID 1-150）
-- doctor_id: 1->schedule 1-10, 2->11-20, ... 15->141-150

-- 患者 李明 (user_id=2): 4条记录 — 已完成(协和内/外/妇)、已预约(协和神内)
-- schedule 1 = doctor 1(协和内科) day1 AM
-- schedule 11= doctor 2(协和外科) day1 AM
-- schedule 31= doctor 4(协和神内) day1 AM
-- schedule 21= doctor 3(协和妇产) day1 AM

-- 患者 user01-09 (user_id=3~11): 每人2-3条记录
-- 混合不同医院、不同科室、不同状态

INSERT INTO registration_record (user_id, patient_name, schedule_id, hospital_id, doctor_id, department_id, registration_time, status, serial_number)
SELECT u.id, u.real_name, s.id, s.hospital_id, s.doctor_id, s.department_id,
  DATE_SUB(s.schedule_date, INTERVAL 2 DAY), rec.s, rec.n
FROM (
  SELECT 2 uid,1 did,0 d,'AM' p,3 s,1 n UNION ALL SELECT 2,2,0,'AM',3,1 UNION ALL SELECT 2,4,0,'AM',1,1 UNION ALL SELECT 2,3,0,'PM',3,1 UNION ALL
  SELECT 3,5,1,'AM',3,1 UNION ALL SELECT 3,6,1,'AM',1,1 UNION ALL SELECT 3,7,1,'PM',4,1 UNION ALL
  SELECT 4,8,2,'AM',3,1 UNION ALL SELECT 4,9,2,'AM',1,1 UNION ALL SELECT 4,1,2,'PM',4,1 UNION ALL
  SELECT 5,10,1,'AM',3,1 UNION ALL SELECT 5,13,1,'AM',1,1 UNION ALL SELECT 5,12,1,'PM',2,1 UNION ALL
  SELECT 6,14,2,'AM',3,1 UNION ALL SELECT 6,15,2,'AM',1,1 UNION ALL SELECT 6,1,2,'PM',4,1 UNION ALL
  SELECT 7,2,3,'AM',3,1 UNION ALL SELECT 7,5,3,'AM',1,1 UNION ALL
  SELECT 8,8,3,'AM',3,1 UNION ALL SELECT 8,11,3,'AM',1,1 UNION ALL
  SELECT 9,10,4,'AM',3,1 UNION ALL SELECT 9,14,4,'AM',1,1 UNION ALL
  SELECT 10,3,3,'PM',3,1 UNION ALL SELECT 10,6,3,'PM',1,1 UNION ALL
  SELECT 11,7,4,'PM',3,1 UNION ALL SELECT 11,13,4,'AM',1,1
) rec
JOIN sys_user u ON u.id = rec.uid
JOIN hospital_doctor d ON d.id = rec.did
JOIN schedule_info s ON s.doctor_id = rec.did
  AND s.schedule_date = DATE_ADD('2026-06-13', INTERVAL rec.d DAY)
  AND s.start_time = IF(rec.p='AM','08:00:00','13:00:00');

-- ============================================================
-- 第九步：根据挂号记录更新排班剩余号源
-- ============================================================
UPDATE schedule_info s
SET s.available_slots = s.total_slots - (
  SELECT COUNT(*) FROM registration_record r
  WHERE r.schedule_id = s.id
    AND r.status IN (1, 2, 3)
)
WHERE s.id IN (SELECT DISTINCT schedule_id FROM registration_record);

-- ============================================================
-- 第十步：重置各表自增值
-- ============================================================
ALTER TABLE sys_user AUTO_INCREMENT = 12;
ALTER TABLE hospital_info AUTO_INCREMENT = 6;
ALTER TABLE hospital_department AUTO_INCREMENT = 14;
ALTER TABLE hospital_dept_link AUTO_INCREMENT = 1;
ALTER TABLE hospital_doctor AUTO_INCREMENT = 16;
ALTER TABLE schedule_info AUTO_INCREMENT = 1;
ALTER TABLE registration_record AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 数据统计
-- ============================================================
SELECT '=== 数据整理完成 ===' AS '';
SELECT '用户' AS tbl, COUNT(*) AS cnt FROM sys_user WHERE deleted = 0
UNION ALL SELECT '医院', COUNT(*) FROM hospital_info WHERE deleted = 0
UNION ALL SELECT '科室', COUNT(*) FROM hospital_department WHERE deleted = 0
UNION ALL SELECT '医院-科室关联', COUNT(*) FROM hospital_dept_link
UNION ALL SELECT '医生', COUNT(*) FROM hospital_doctor WHERE deleted = 0
UNION ALL SELECT '排班', COUNT(*) FROM schedule_info WHERE deleted = 0
UNION ALL SELECT '挂号记录', COUNT(*) FROM registration_record WHERE deleted = 0;
