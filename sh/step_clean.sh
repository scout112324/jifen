#!/bin/bash

echo "开始删除已分包的原始文件..."

# 删除已经分包的服务相关页面（保留index.vue）
rm -rf pages/index/service

# 删除已经分包的闲置相关页面（保留index.vue）
rm -rf pages/unused/free.vue
rm -rf pages/unused/detailUnused
rm -rf pages/unused/addUnused
rm -rf pages/unused/payDetail.vue
rm -rf pages/unused/address.vue

# 删除已经分包的资讯相关页面（保留index.vue）
rm -rf pages/message/detailMessage

# 删除已经分包的用户相关页面（保留index.vue）
rm -rf pages/user/collection
rm -rf pages/user/upvote
rm -rf pages/user/message
rm -rf pages/user/activity
rm -rf pages/user/publish
rm -rf pages/user/trading
rm -rf pages/user/feedback
rm -rf pages/user/chat
rm -rf pages/user/editInfo.vue
rm -rf pages/user/myRelease
rm -rf pages/user/myCollection
rm -rf pages/user/contactUS
rm -rf pages/user/myWallet

echo "删除完成！现在只保留了TabBar入口页面在pages目录中。"