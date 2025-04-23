#!/bin/bash

echo "修复公共模块引用路径..."

# 修复 dateTime.js 的引用
find subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../common/dateTime.js|@/common/dateTime.js|g' {} \;

# 修复 store 的引用
find subpkg_unused -type f -name "*.vue" -exec sed -i '' 's|../../../store|@/store|g' {} \;

# 修复其他可能的公共模块引用
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../api/|@/api/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../utils/|@/utils/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../components/|@/components/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../common/|@/common/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../../static/|@/static/|g' {} \;

# 修复二级相对路径引用
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../api/|@/api/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../utils/|@/utils/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../components/|@/components/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../common/|@/common/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../store|@/store|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.vue" -exec sed -i '' 's|../../static/|@/static/|g' {} \;

# 修复js文件中的引用
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../api/|@/api/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../utils/|@/utils/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../components/|@/components/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../common/|@/common/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../store|@/store|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../../static/|@/static/|g' {} \;

# 修复二级相对路径js文件引用
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../api/|@/api/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../utils/|@/utils/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../components/|@/components/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../common/|@/common/|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../store|@/store|g' {} \;
find subpkg_service subpkg_unused subpkg_message subpkg_user -type f -name "*.js" -exec sed -i '' 's|../../static/|@/static/|g' {} \;

echo "公共模块路径修复完成！"