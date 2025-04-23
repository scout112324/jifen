#!/bin/bash

echo "将相对路径修改为绝对路径引用..."

# 修复 chat.vue 中的组件引用路径
sed -i '' 's|../../../components/submit.vue|@/components/submit.vue|g' subpkg_user/chat/chat.vue 2>/dev/null

# 检查并修复其他组件引用
find subpkg_service -type f -name "*.vue" -exec sed -i '' 's|./components/intraCityItem.vue|@/pages/index/service/components/intraCityItem.vue|g' {} \; 2>/dev/null
find subpkg_service -type f -name "*.vue" -exec sed -i '' 's|./components/partTimeItem.vue|@/pages/index/service/components/partTimeItem.vue|g' {} \; 2>/dev/null

echo "组件路径修复完成！"