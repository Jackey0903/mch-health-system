INSERT IGNORE INTO sys_role (
  id, role_name, role_key, description, status, create_time, update_time
) VALUES
  (1, '普通用户', 'user', '系统普通用户', 1, NOW(), NOW()),
  (2, '医生', 'doctor', '妇幼保健医生', 1, NOW(), NOW()),
  (3, '管理员', 'admin', '系统管理员', 1, NOW(), NOW());

INSERT IGNORE INTO sys_user (
  id, username, password, real_name, phone, id_card, email, status, create_time, update_time, last_login_time
) VALUES
  (1, 'parent_demo', '$2y$10$BnJyrUAyGCwl1GpxrUJNIefWfP87PSXMthkKe31TuFtV4JKJIBhhe', '王丽', '13800000001', '410000199505061234', 'parent_demo@example.com', 1, NOW(), NOW(), NULL),
  (2, 'doctor_demo', '$2y$10$BnJyrUAyGCwl1GpxrUJNIefWfP87PSXMthkKe31TuFtV4JKJIBhhe', '张敏医生', '13800000002', '410000198603151256', 'doctor_demo@example.com', 1, NOW(), NOW(), NULL),
  (3, 'admin_demo', '$2y$10$BnJyrUAyGCwl1GpxrUJNIefWfP87PSXMthkKe31TuFtV4JKJIBhhe', '系统管理员', '13800000003', '410000198201017654', 'admin_demo@example.com', 1, NOW(), NOW(), NULL);

INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES
  (1, 1),
  (2, 2),
  (3, 3);

INSERT IGNORE INTO family_member (
  id, user_id, real_name, gender, relationship, phone, birth_date, remark, create_time, update_time
) VALUES
  (1, 1, '李强', 1, '配偶', '13800000101', '1992-08-09', '常用紧急联系人', NOW(), NOW()),
  (2, 1, '李悦', 0, '女儿', '13800000102', '2025-10-15', '新生儿档案已建立', NOW(), NOW());

INSERT IGNORE INTO maternal_profile (
  id, user_id, name, id_card, birth_date, nationality, marital_status, education, occupation, phone,
  current_address, registered_address, husband_name, husband_phone, last_menstrual_period, expected_due_date,
  gravidity, parity, abortion_count, gestational_weeks, blood_type, height, pre_pregnancy_weight, is_high_risk,
  high_risk_factors, allergy_history, medical_history, family_history, hospital_id, doctor_id, registration_date,
  status, remark, create_time, update_time
) VALUES (
  1, 1, '王丽', '410000199505061234', '1995-05-06', '汉族', 1, '本科', '教师', '13800000001',
  '河南省周口市川汇区健康路1号', '河南省周口市川汇区人民路8号', '李强', '13800000101', '2025-01-10', '2025-10-18',
  2, 1, 0, 39, 'A', 165.0, 54.5, 1,
  '妊娠期贫血、孕晚期血压偏高', '无', '无重大慢性病史', '母亲有高血压病史', 1, 2, '2025-02-02',
  1, '已完成围产期管理，适合作为系统演示样例', NOW(), NOW()
);

INSERT IGNORE INTO prenatal_checkup (
  id, profile_id, maternal_id, checkup_date, gestational_weeks, hospital_id, doctor_id, doctor_name, weight,
  systolic_pressure, diastolic_pressure, blood_pressure, fundal_height, abdominal_circumference, fetal_heart_rate,
  fetal_position, fetal_presentation, hemoglobin, urine_protein, blood_glucose, ultrasound_result, other_examinations,
  diagnosis, guidance, next_checkup_date, is_high_risk, high_risk_factors, remark, create_time, update_time
) VALUES
  (
    1, 1, 1, '2025-08-20', 31, 1, 2, '张敏医生', 63.0,
    128, 82, '128/82', 29.5, 92.0, 145,
    '头位', 'LOA', 106.0, '-', 5.0, '胎儿发育与孕周相符，胎盘位置正常', '血常规、尿常规已完成',
    '继续密切观察血压', '低盐饮食，监测胎动，2周后复诊', '2025-09-03', 1, '孕晚期血压偏高', '整体情况稳定', NOW(), NOW()
  ),
  (
    2, 1, 1, '2025-09-10', 34, 1, 2, '张敏医生', 64.2,
    132, 86, '132/86', 31.0, 95.0, 144,
    '头位', 'LOA', 108.0, '-', 5.2, '羊水量正常，胎心规律', '胎监结果正常',
    '高危因素仍需持续追踪', '控制体重增长，出现头痛头晕及时就诊', '2025-09-24', 1, '妊娠期高血压风险', '建议继续纳入高危随访', NOW(), NOW()
  );

INSERT IGNORE INTO delivery_record (
  id, maternal_id, delivery_date, delivery_time, gestational_weeks, hospital_id, doctor_id, doctor_name,
  delivery_type, delivery_place, labor_duration, postpartum_bleeding, perineum_condition, placenta_condition,
  membrane_condition, baby_gender, baby_weight, baby_length, apgar1min, apgar5min, baby_health_status,
  baby_abnormality, complications, maternal_condition, remark, create_time, update_time
) VALUES (
  1, 1, '2025-10-15', '2025-10-15 08:36:00', 39, 1, 2, '张敏医生',
  1, 1, 7.5, 280, 1, 1,
  1, 0, 3200, 50.5, 9, 10, 1,
  '无', '无明显产后并发症', '产妇生命体征平稳，恢复良好', '顺产分娩，母婴情况良好', NOW(), NOW()
);

INSERT IGNORE INTO child_profile (
  id, user_id, maternal_id, name, gender, birth_date, birth_weight, birth_length, gestational_weeks, id_card,
  nationality, father_name, father_phone, mother_name, mother_phone, home_address, registered_address, blood_type,
  is_premature, is_low_birth_weight, birth_defects, allergy_history, medical_history, family_history, hospital_id,
  doctor_id, registration_date, status, remark, create_time, update_time
) VALUES (
  1, 1, 1, '李悦', 0, '2025-10-15', 3200, 50.5, 39, '410000202510150028',
  '汉族', '李强', '13800000101', '王丽', '13800000001', '河南省周口市川汇区健康路1号', '河南省周口市川汇区人民路8号', 'A',
  0, 0, '无', '无', '无', '外祖母有高血压病史', 1,
  2, '2025-10-20', 1, '儿童档案用于生长发育与接种演示', NOW(), NOW()
);

INSERT IGNORE INTO growth_record (
  id, child_id, record_date, age_months, height, weight, head_circumference, chest_circumference, bmi,
  anterior_fontanelle, teeth_count, vision_left, vision_right, hearing, hemoglobin, nutrition_status,
  weight_evaluation, height_evaluation, development_assessment, guidance, hospital_id, doctor_id, doctor_name,
  remark, create_time, update_time
) VALUES
  (
    1, 1, '2025-11-15', 1, 54.0, 4.2, 36.0, 35.0, 14.4,
    2.5, 0, '未测', '未测', 1, 118.0, 1,
    '正常', '正常', '吃奶、睡眠及反应良好', '继续母乳喂养，保持维生素D补充', 1, 2, '张敏医生',
    '首月体检正常', NOW(), NOW()
  ),
  (
    2, 1, '2026-02-15', 4, 63.5, 6.8, 40.5, 40.0, 16.9,
    1.5, 0, '未测', '未测', 1, 120.0, 1,
    '正常', '正常', '大运动与精细动作发育符合月龄', '增加抬头训练和亲子互动', 1, 2, '张敏医生',
    '可继续按计划体检', NOW(), NOW()
  );

INSERT IGNORE INTO vaccination_record (
  id, child_id, vaccine_name, vaccine_code, batch_no, dose_number, total_doses, vaccine_type, vaccine_batch,
  vaccination_date, next_date, vaccination_site, vaccination_route, dosage, hospital_id, hospital, doctor_id,
  doctor_name, reaction, manufacturer, valid_until, status, contraindication_reason, adverse_reaction, remark,
  create_time, update_time
) VALUES
  (
    1, 1, '乙肝疫苗', 'HBV-001', 'HB202510A', 1, 3, '一类', 'HB202510A',
    '2025-10-16', '2025-11-16', '上臂三角肌', '肌内注射', 0.5, 1, '周口市妇幼保健院', 2,
    '张敏医生', '无', '国药集团', '2027-10-01', 1, NULL, NULL, '出生后首剂已完成', NOW(), NOW()
  ),
  (
    2, 1, '脊灰灭活疫苗', 'IPV-002', 'IP202602B', 1, 4, '一类', 'IP202602B',
    '2026-02-20', '2026-03-20', '上臂外侧', '肌内注射', 0.5, 1, '周口市妇幼保健院', 2,
    '张敏医生', '接种后局部轻微红肿', '中生集团', '2027-12-01', 1, NULL, '轻微红肿已自行缓解', '按计划完成接种', NOW(), NOW()
  );

INSERT IGNORE INTO service_item (
  id, name, code, category, description, price, duration, target_group, hospital_id, status, sort, create_time, update_time
) VALUES
  (1, '孕晚期产检套餐', 'PRENATAL_LATE', '孕产保健', '适用于孕28周后的常规检查与高危筛查', 120.00, 40, 1, 1, 1, 1, NOW(), NOW()),
  (2, '新生儿42天复查', 'NEWBORN_42D', '儿童保健', '用于评估新生儿喂养、黄疸及生长情况', 80.00, 30, 2, 1, 1, 2, NOW(), NOW()),
  (3, '儿童生长发育评估', 'CHILD_GROWTH', '儿童保健', '提供身高体重评估、营养建议和曲线分析', 68.00, 30, 2, 1, 1, 3, NOW(), NOW());

INSERT IGNORE INTO appointment (
  id, appointment_no, user_id, service_id, appointment_time, notes, maternal_id, child_id, appointment_date,
  start_time, end_time, hospital_id, doctor_id, doctor_name, status, cancel_reason, cancel_time, patient_name,
  patient_phone, remark, create_time, update_time
) VALUES
  (
    1, 'AP20260215001', 1, 3, '2026-02-15 09:00:00', '希望结合生长曲线给出营养建议', NULL, 1, '2026-02-15',
    '09:00:00', '09:30:00', 1, 2, '张敏医生', 2, NULL, NULL, '李悦',
    '13800000001', '已完成服务，可进行评价', NOW(), NOW()
  ),
  (
    2, 'AP20260312002', 1, 2, '2026-03-12 10:00:00', '42天复查演示预约', NULL, 1, '2026-03-12',
    '10:00:00', '10:30:00', 1, 2, '张敏医生', 0, NULL, NULL, '李悦',
    '13800000001', '待医生确认', NOW(), NOW()
  );

INSERT IGNORE INTO service_feedback (
  id, appointment_id, user_id, rating, attitude_rating, professional_rating, environment_rating, content,
  is_anonymous, reply, reply_time, reply_user_id, status, create_time, update_time
) VALUES (
  1, 1, 1, 5, 5, 5, 4, '医生解释清楚，曲线图和营养建议都很直观，对后续喂养有帮助。',
  0, '感谢反馈，后续可按提醒继续来院复查。', NOW(), 2, 1, NOW(), NOW()
);

INSERT IGNORE INTO health_reminder (
  id, user_id, maternal_id, child_id, reminder_type, title, content, video_url, reminder_date, reminder_time, business_id,
  is_sent, sent_time, is_read, read_time, status, create_time, update_time
) VALUES
  (
    1, 1, NULL, 1, 2, '儿童接种提醒', '李悦下一次脊灰疫苗接种时间为2026-03-20，请提前预约接种。', NULL, '2026-03-18',
    '2026-03-18 09:00:00', 2, 1, NOW(), 0, NULL, 1, NOW(), NOW()
  ),
  (
    2, 1, NULL, 1, 5, '婴幼儿被动操视频指导', '医生为您推送了一段婴幼儿被动操教学视频，可在提醒中心直接播放。', 'https://www.w3schools.com/html/mov_bbb.mp4', '2026-03-11',
    '2026-03-11 18:00:00', 2, 1, NOW(), 0, NULL, 1, NOW(), NOW()
  );

INSERT IGNORE INTO consultation (
  id, consultation_no, user_id, doctor_id, consultation_type, category, title, content, attachments, reply,
  reply_time, status, rating, evaluation, evaluation_time, close_time, remark, create_time, update_time
) VALUES
  (
    1, 'CO20260301001', 1, 2, 1, '孕期保健', '孕晚期腿部浮肿是否正常',
    '最近一周下午腿部浮肿明显，休息后会缓解，想咨询是否需要提前就诊。', NULL,
    '孕晚期轻度水肿较常见，但如果伴随头痛、血压升高或尿蛋白异常，应尽快复诊。建议先连续监测血压并减少久站。',
    '2026-03-01 15:30:00', 2, 5, '回复及时，建议明确。', '2026-03-02 10:00:00', NULL,
    '可作为在线咨询闭环演示数据', NOW(), NOW()
  ),
  (
    2, 'CO20260305002', 1, 2, 2, '儿童喂养', '宝宝四个月后是否需要加辅食',
    '目前纯母乳喂养，担心宝宝体重增长偏慢，想知道是否需要提前添加辅食。', NULL,
    NULL, NULL, 1, NULL, NULL, NULL, NULL,
    '待医生回复', NOW(), NOW()
  );

INSERT IGNORE INTO knowledge_content (
  id, title, summary, content, category, target_group, cover_image, video_url, author, source, tags,
  view_count, like_count, collect_count, is_top, is_recommend, publish_status, publish_time, create_user_id,
  create_time, update_time
) VALUES
  (
    1, '孕晚期高血压家庭监测指南', '介绍孕晚期血压自测要点、异常警戒线与就医建议。',
    '孕晚期是妊娠期高血压疾病的高发阶段。建议每天固定时间测量血压并做好记录，如收缩压大于等于140mmHg或舒张压大于等于90mmHg，应及时联系医生。日常饮食以清淡为主，保证优质蛋白和足够休息。',
    '孕产保健', 1, 'https://images.unsplash.com/photo-1516574187841-cb9cc2ca948b?auto=format&fit=crop&w=800&q=80',
    '', '周口市妇幼保健院', '院内宣教资料', '孕晚期,高血压,家庭监测',
    126, 18, 6, 1, 1, 1, NOW(), 3, NOW(), NOW()
  ),
  (
    2, '新生儿42天复查要做什么', '梳理42天复查项目、喂养评估和常见问题。',
    '新生儿42天复查通常包括体格生长评估、黄疸恢复情况、神经行为观察和喂养指导。家长应携带接种记录，记录宝宝近一周吃奶、排便和睡眠情况，便于医生综合判断。',
    '儿童保健', 2, 'https://images.unsplash.com/photo-1515488042361-ee00e0ddd4e4?auto=format&fit=crop&w=800&q=80',
    '', '周口市妇幼保健院', '门诊健康教育', '新生儿,42天复查,喂养',
    88, 12, 4, 0, 1, 1, NOW(), 3, NOW(), NOW()
  ),
  (
    3, '婴幼儿被动操教学视频', '配合视频介绍0-6个月婴幼儿居家被动操动作和注意事项。',
    '婴幼儿被动操可以促进感觉统合和亲子互动，但必须在宝宝情绪稳定、室温适宜的情况下进行。动作要轻柔、节奏平稳，出现哭闹明显或面色异常应立即停止。',
    '视频课程', 2, 'https://images.unsplash.com/photo-1544126592-807ade215a0b?auto=format&fit=crop&w=800&q=80',
    'https://www.w3schools.com/html/mov_bbb.mp4', '周口市妇幼保健院', '视频宣教', '视频,婴幼儿,被动操',
    65, 9, 3, 0, 1, 1, NOW(), 3, NOW(), NOW()
  );
