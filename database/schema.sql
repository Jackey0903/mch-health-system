-- ============================================
-- 妇幼健康信息管理系统数据库设计
-- 数据库: mch_health
-- 字符集: UTF8MB4
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS mch_health 
DEFAULT CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

USE mch_health;

-- ============================================
-- 用户权限模块
-- ============================================

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码(bcrypt加密)',
  real_name VARCHAR(50) COMMENT '真实姓名',
  phone VARCHAR(20) COMMENT '手机号',
  email VARCHAR(100) COMMENT '邮箱',
  avatar VARCHAR(255) COMMENT '头像URL',
  gender TINYINT COMMENT '性别:0女1男',
  birth_date DATE COMMENT '出生日期',
  id_card VARCHAR(18) COMMENT '身份证号',
  address VARCHAR(255) COMMENT '地址',
  status TINYINT DEFAULT 1 COMMENT '状态:0禁用1启用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_username (username),
  INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
  description VARCHAR(255) COMMENT '角色描述',
  status TINYINT DEFAULT 1 COMMENT '状态:0禁用1启用',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
DROP TABLE IF EXISTS sys_permission;
CREATE TABLE sys_permission (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
  permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
  permission_key VARCHAR(100) NOT NULL COMMENT '权限标识',
  type TINYINT COMMENT '类型:1菜单2按钮',
  parent_id BIGINT DEFAULT 0 COMMENT '父级ID',
  path VARCHAR(255) COMMENT '路由路径',
  component VARCHAR(255) COMMENT '组件路径',
  icon VARCHAR(50) COMMENT '图标',
  sort INT DEFAULT 0 COMMENT '排序',
  status TINYINT DEFAULT 1 COMMENT '状态',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 用户角色关联表
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
  user_id BIGINT NOT NULL COMMENT '用户ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY(user_id, role_id),
  INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
DROP TABLE IF EXISTS sys_role_permission;
CREATE TABLE sys_role_permission (
  role_id BIGINT NOT NULL COMMENT '角色ID',
  permission_id BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY(role_id, permission_id),
  INDEX idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ============================================
-- 孕产妇健康模块
-- ============================================

-- 孕产妇档案表
DROP TABLE IF EXISTS maternal_profile;
CREATE TABLE maternal_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '档案ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  husband_name VARCHAR(50) COMMENT '丈夫姓名',
  husband_phone VARCHAR(20) COMMENT '丈夫电话',
  lmp DATE COMMENT '末次月经日期',
  edd DATE COMMENT '预产期',
  gravidity INT DEFAULT 1 COMMENT '孕次',
  parity INT DEFAULT 0 COMMENT '产次',
  blood_type VARCHAR(10) COMMENT '血型',
  allergies VARCHAR(500) COMMENT '过敏史',
  medical_history TEXT COMMENT '既往病史',
  family_history TEXT COMMENT '家族病史',
  high_risk TINYINT DEFAULT 0 COMMENT '高危标识:0否1是',
  risk_level VARCHAR(20) COMMENT '风险等级:低危/中危/高危',
  risk_factors VARCHAR(500) COMMENT '高危因素',
  current_status VARCHAR(50) COMMENT '当前状态:备孕/已孕/已分娩',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_user_id (user_id),
  INDEX idx_edd (edd),
  INDEX idx_high_risk (high_risk)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='孕产妇档案表';

-- 产检记录表
DROP TABLE IF EXISTS prenatal_checkup;
CREATE TABLE prenatal_checkup (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '产检ID',
  profile_id BIGINT NOT NULL COMMENT '档案ID',
  checkup_date DATE NOT NULL COMMENT '检查日期',
  gestational_weeks INT COMMENT '孕周',
  weight DECIMAL(5,2) COMMENT '体重(kg)',
  blood_pressure VARCHAR(20) COMMENT '血压(mmHg)',
  fundal_height DECIMAL(5,2) COMMENT '宫高(cm)',
  abdominal_circumference DECIMAL(5,2) COMMENT '腹围(cm)',
  fetal_heart_rate INT COMMENT '胎心率(次/分)',
  fetal_position VARCHAR(20) COMMENT '胎位',
  edema VARCHAR(50) COMMENT '水肿情况',
  urine_protein VARCHAR(20) COMMENT '尿蛋白',
  hemoglobin DECIMAL(5,2) COMMENT '血红蛋白(g/L)',
  blood_sugar DECIMAL(5,2) COMMENT '血糖(mmol/L)',
  ultrasound_findings TEXT COMMENT 'B超检查结果',
  other_examinations TEXT COMMENT '其他检查',
  doctor_advice TEXT COMMENT '医生建议',
  next_checkup_date DATE COMMENT '下次检查日期',
  doctor_id BIGINT COMMENT '检查医生ID',
  hospital VARCHAR(100) COMMENT '检查医院',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_profile_id (profile_id),
  INDEX idx_checkup_date (checkup_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产检记录表';

-- 分娩记录表
DROP TABLE IF EXISTS delivery_record;
CREATE TABLE delivery_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分娩记录ID',
  profile_id BIGINT NOT NULL COMMENT '档案ID',
  delivery_date DATE NOT NULL COMMENT '分娩日期',
  delivery_type VARCHAR(50) COMMENT '分娩方式:顺产/剖宫产/助产',
  gestational_age INT COMMENT '孕周',
  labor_duration INT COMMENT '产程时长(小时)',
  birth_weight DECIMAL(5,2) COMMENT '出生体重(g)',
  birth_length DECIMAL(5,2) COMMENT '出生身长(cm)',
  apgar_1min INT COMMENT 'Apgar评分1分钟',
  apgar_5min INT COMMENT 'Apgar评分5分钟',
  gender TINYINT COMMENT '婴儿性别:0女1男',
  placenta VARCHAR(50) COMMENT '胎盘情况',
  amniotic_fluid VARCHAR(50) COMMENT '羊水情况',
  complications TEXT COMMENT '并发症',
  baby_health VARCHAR(255) COMMENT '新生儿健康状况',
  hospital VARCHAR(100) COMMENT '分娩医院',
  doctor_id BIGINT COMMENT '接生医生ID',
  notes TEXT COMMENT '备注',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_profile_id (profile_id),
  INDEX idx_delivery_date (delivery_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分娩记录表';

-- ============================================
-- 儿童健康模块
-- ============================================

-- 儿童档案表
DROP TABLE IF EXISTS child_profile;
CREATE TABLE child_profile (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '儿童档案ID',
  maternal_id BIGINT COMMENT '母亲档案ID',
  user_id BIGINT COMMENT '关联用户ID',
  name VARCHAR(50) NOT NULL COMMENT '儿童姓名',
  gender TINYINT COMMENT '性别:0女1男',
  birth_date DATE NOT NULL COMMENT '出生日期',
  birth_weight DECIMAL(5,2) COMMENT '出生体重(kg)',
  birth_length DECIMAL(5,2) COMMENT '出生身长(cm)',
  blood_type VARCHAR(10) COMMENT '血型',
  birth_hospital VARCHAR(100) COMMENT '出生医院',
  special_notes TEXT COMMENT '特殊说明',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_maternal_id (maternal_id),
  INDEX idx_user_id (user_id),
  INDEX idx_birth_date (birth_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='儿童档案表';

-- 生长发育记录表
DROP TABLE IF EXISTS growth_record;
CREATE TABLE growth_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
  child_id BIGINT NOT NULL COMMENT '儿童ID',
  record_date DATE NOT NULL COMMENT '记录日期',
  age_months INT COMMENT '月龄',
  height DECIMAL(5,2) COMMENT '身高(cm)',
  weight DECIMAL(5,2) COMMENT '体重(kg)',
  head_circumference DECIMAL(5,2) COMMENT '头围(cm)',
  chest_circumference DECIMAL(5,2) COMMENT '胸围(cm)',
  weight_height_ratio DECIMAL(5,2) COMMENT '身长别体重',
  bmi DECIMAL(5,2) COMMENT 'BMI指数',
  height_percentile DECIMAL(5,2) COMMENT '身高百分位',
  weight_percentile DECIMAL(5,2) COMMENT '体重百分位',
  development_assessment TEXT COMMENT '发育评估',
  doctor_advice TEXT COMMENT '医生建议',
  doctor_id BIGINT COMMENT '检查医生ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_child_id (child_id),
  INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生长发育记录表';

-- 疫苗接种记录表
DROP TABLE IF EXISTS vaccination_record;
CREATE TABLE vaccination_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '接种记录ID',
  child_id BIGINT NOT NULL COMMENT '儿童ID',
  vaccine_name VARCHAR(100) NOT NULL COMMENT '疫苗名称',
  vaccine_type VARCHAR(50) COMMENT '疫苗类型:一类/二类',
  vaccine_code VARCHAR(50) COMMENT '疫苗编码',
  dose_number INT COMMENT '剂次',
  total_doses INT COMMENT '总剂次',
  vaccination_date DATE NOT NULL COMMENT '接种日期',
  next_date DATE COMMENT '下次接种日期',
  vaccination_site VARCHAR(50) COMMENT '接种部位',
  vaccine_batch VARCHAR(50) COMMENT '疫苗批号',
  hospital VARCHAR(100) COMMENT '接种医院',
  doctor_name VARCHAR(50) COMMENT '接种医生',
  reaction TEXT COMMENT '接种反应',
  notes TEXT COMMENT '备注',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_child_id (child_id),
  INDEX idx_vaccine_name (vaccine_name),
  INDEX idx_next_date (next_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='疫苗接种记录表';

-- ============================================
-- 预约服务模块
-- ============================================

-- 服务项目表
DROP TABLE IF EXISTS service_item;
CREATE TABLE service_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '服务ID',
  name VARCHAR(100) NOT NULL COMMENT '服务名称',
  category VARCHAR(50) COMMENT '服务类别',
  description TEXT COMMENT '服务描述',
  target_group VARCHAR(50) COMMENT '适用人群',
  duration_minutes INT COMMENT '服务时长(分钟)',
  price DECIMAL(10,2) COMMENT '价格',
  image_url VARCHAR(255) COMMENT '图片',
  status TINYINT DEFAULT 1 COMMENT '状态:0下架1上架',
  sort INT DEFAULT 0 COMMENT '排序',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_category (category),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务项目表';

-- 预约记录表
DROP TABLE IF EXISTS appointment;
CREATE TABLE appointment (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预约ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  service_id BIGINT NOT NULL COMMENT '服务ID',
  appointment_time DATETIME NOT NULL COMMENT '预约时间',
  status TINYINT DEFAULT 0 COMMENT '状态:0待确认1已确认2已完成3已取消',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  notes TEXT COMMENT '备注',
  doctor_id BIGINT COMMENT '服务医生ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_user_id (user_id),
  INDEX idx_service_id (service_id),
  INDEX idx_appointment_time (appointment_time),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约记录表';

-- 服务反馈表
DROP TABLE IF EXISTS service_feedback;
CREATE TABLE service_feedback (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '反馈ID',
  appointment_id BIGINT NOT NULL COMMENT '预约ID',
  rating INT COMMENT '评分(1-5)',
  content TEXT COMMENT '反馈内容',
  reply TEXT COMMENT '回复内容',
  reply_at DATETIME COMMENT '回复时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_appointment_id (appointment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务反馈表';

-- ============================================
-- 健康知识模块
-- ============================================

-- 知识内容表
DROP TABLE IF EXISTS knowledge_content;
CREATE TABLE knowledge_content (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '知识ID',
  title VARCHAR(200) NOT NULL COMMENT '标题',
  category VARCHAR(50) COMMENT '分类',
  summary VARCHAR(500) COMMENT '摘要',
  content TEXT COMMENT '内容',
  video_url VARCHAR(500) COMMENT '视频URL',
  cover_image VARCHAR(255) COMMENT '封面图片',
  tags VARCHAR(255) COMMENT '标签',
  view_count INT DEFAULT 0 COMMENT '浏览次数',
  like_count INT DEFAULT 0 COMMENT '点赞数',
  publish_status TINYINT DEFAULT 0 COMMENT '发布状态:0草稿1已发布',
  author_id BIGINT COMMENT '作者ID',
  publish_time DATETIME COMMENT '发布时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_category (category),
  INDEX idx_publish_status (publish_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识内容表';

-- ============================================
-- 其他模块
-- ============================================

-- 健康提醒表
DROP TABLE IF EXISTS health_reminder;
CREATE TABLE health_reminder (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提醒ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  maternal_id BIGINT COMMENT '孕产妇档案ID',
  child_id BIGINT COMMENT '儿童档案ID',
  reminder_type INT COMMENT '提醒类型',
  title VARCHAR(100) NOT NULL COMMENT '提醒标题',
  content VARCHAR(500) NOT NULL COMMENT '提醒内容',
  video_url VARCHAR(500) COMMENT '视频URL',
  reminder_date DATE NOT NULL COMMENT '提醒日期',
  reminder_time DATETIME COMMENT '提醒时间',
  business_id BIGINT COMMENT '关联业务ID',
  is_sent TINYINT DEFAULT 0 COMMENT '是否已发送',
  sent_time DATETIME COMMENT '发送时间',
  is_read TINYINT DEFAULT 0 COMMENT '是否已读',
  read_time DATETIME COMMENT '读取时间',
  status INT DEFAULT 1 COMMENT '状态',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_user_id (user_id),
  INDEX idx_reminder_time (reminder_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康提醒表';

-- 在线咨询表
DROP TABLE IF EXISTS consultation;
CREATE TABLE consultation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '咨询ID',
  consultation_no VARCHAR(50) NOT NULL COMMENT '咨询编号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  doctor_id BIGINT COMMENT '医生ID',
  consultation_type TINYINT DEFAULT 1 COMMENT '咨询类型',
  category VARCHAR(50) COMMENT '咨询分类',
  title VARCHAR(200) NOT NULL COMMENT '咨询标题',
  content TEXT NOT NULL COMMENT '咨询问题',
  attachments VARCHAR(2000) COMMENT '附件',
  reply TEXT COMMENT '医生回复',
  reply_time DATETIME COMMENT '回复时间',
  status TINYINT DEFAULT 1 COMMENT '状态:1待回复2已回复3已完成4已关闭',
  rating INT COMMENT '评分',
  evaluation VARCHAR(500) COMMENT '评价内容',
  evaluation_time DATETIME COMMENT '评价时间',
  close_time DATETIME COMMENT '关闭时间',
  remark VARCHAR(500) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_consultation_no (consultation_no),
  INDEX idx_user_id (user_id),
  INDEX idx_doctor_id (doctor_id),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='在线咨询表';

-- 家庭成员表
DROP TABLE IF EXISTS family_member;
CREATE TABLE family_member (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '家庭成员ID',
  user_id BIGINT NOT NULL COMMENT '所属用户ID',
  real_name VARCHAR(50) NOT NULL COMMENT '姓名',
  gender TINYINT COMMENT '性别:0女1男',
  relationship VARCHAR(20) NOT NULL COMMENT '关系',
  phone VARCHAR(20) COMMENT '手机号',
  birth_date DATE COMMENT '出生日期',
  remark VARCHAR(255) COMMENT '备注',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_family_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='家庭成员表';

-- 操作日志表
DROP TABLE IF EXISTS sys_operation_log;
CREATE TABLE sys_operation_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
  user_id BIGINT COMMENT '用户ID',
  username VARCHAR(50) COMMENT '用户名',
  operation VARCHAR(100) COMMENT '操作描述',
  method VARCHAR(200) COMMENT '方法名',
  params TEXT COMMENT '请求参数',
  ip VARCHAR(50) COMMENT 'IP地址',
  status TINYINT COMMENT '状态:0失败1成功',
  error_msg TEXT COMMENT '错误信息',
  duration BIGINT COMMENT '执行时长(ms)',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_user_id (user_id),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
