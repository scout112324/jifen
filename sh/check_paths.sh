#!/bin/bash

# 检查页面跳转路径
echo "检查页面跳转路径..."
grep -r -E 'uni\.(navigateTo|redirectTo|reLaunch|switchTab)\s*\(\s*\{.*url' --include="*.vue" --include="*.js" . 

# 检查navigator组件
echo "检查navigator组件..."
grep -r -E '<navigator.*url=' --include="*.vue" .

# 检查静态资源路径
echo "检查静态资源引用..."
grep -r -E '\bstatic\/.*\.(png|jpg|jpeg|gif|svg)' --include="*.vue" --include="*.js" --include="*.wxss" --include="*.css" .