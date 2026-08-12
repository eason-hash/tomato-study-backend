-- MySQL 启动时自动执行的清理脚本
-- 将此文件路径配置到 my.ini 的 init_file 参数中
USE tomato_study;
CALL cleanup_old_data();
