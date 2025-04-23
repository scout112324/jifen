#!/bin/bash

# 创建备份目录
mkdir -p backup_before_migration

# 备份原始文件
echo "备份重要文件..."
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec cp {} backup_before_migration/ \;

# 搜索和替换路径
echo "更新页面跳转路径..."

# 服务相关路径
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/index/service/|/subpkg_service/|g' {} \;

# 闲置相关路径
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/unused/free|/subpkg_unused/free|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/unused/detailUnused|/subpkg_unused/detailUnused|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/unused/addUnused|/subpkg_unused/addUnused|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/unused/payDetail|/subpkg_unused/payDetail|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/unused/address|/subpkg_unused/address|g' {} \;

# 资讯相关路径
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/message/detailMessage|/subpkg_message/detailMessage|g' {} \;

# 用户相关路径
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/collection|/subpkg_user/collection|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/upvote|/subpkg_user/upvote|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/message|/subpkg_user/message|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/activity|/subpkg_user/activity|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/publish|/subpkg_user/publish|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/trading|/subpkg_user/trading|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/feedback|/subpkg_user/feedback|g' {} \;
find . -type f \( -name "*.vue" -o -name "*.js" \) -not -path "./node_modules/*" -not -path "./unpackage/*" -exec sed -i '' 's|/pages/user/chat|/subpkg_user/chat|g' {} \;

echo "路径更新完成!"