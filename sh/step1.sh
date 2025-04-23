#!/bin/bash

# 创建分包目录结构
mkdir -p subpkg_service
mkdir -p subpkg_unused
mkdir -p subpkg_message
mkdir -p subpkg_user

# 服务相关页面迁移
echo "正在迁移服务相关页面..."
# 创建目录结构
mkdir -p subpkg_service/modules
# 复制文件和目录
cp -r pages/index/service/service.vue subpkg_service/
cp -r pages/index/service/community.vue subpkg_service/
cp -r pages/index/service/partTime.vue subpkg_service/
cp -r pages/index/service/houseTransfer.vue subpkg_service/
cp -r pages/index/service/lookForPeople.vue subpkg_service/
cp -r pages/index/service/intraCityActivity.vue subpkg_service/
cp -r pages/index/service/largeShipmentClearance.vue subpkg_service/
cp -r pages/index/service/decoration.vue subpkg_service/ 2>/dev/null || echo "装修服务页面不存在"
cp -r pages/index/service/convenientService.vue subpkg_service/ 2>/dev/null || echo "便民服务页面不存在"
cp -r pages/index/service/businessCooperation.vue subpkg_service/ 2>/dev/null || echo "商务合作页面不存在"
cp -r pages/index/service/notice subpkg_service/

# 创建并复制模块目录
cp -r pages/index/service/modules/serviceDetail subpkg_service/modules/
cp -r pages/index/service/modules/partTimePublish subpkg_service/modules/
cp -r pages/index/service/modules/partTimeDetail subpkg_service/modules/
cp -r pages/index/service/modules/houseTransferDetail subpkg_service/modules/
cp -r pages/index/service/modules/houseTransferPublish subpkg_service/modules/
cp -r pages/index/service/modules/lookForPeopleDetail subpkg_service/modules/
cp -r pages/index/service/modules/lookForPeoplePublish subpkg_service/modules/
cp -r pages/index/service/modules/intraCityDetail subpkg_service/modules/
cp -r pages/index/service/modules/intraCityPublish subpkg_service/modules/
cp -r pages/index/service/modules/largeShipmentDetail subpkg_service/modules/
cp -r pages/index/service/modules/largeShipmentPublish subpkg_service/modules/
cp -r pages/index/service/modules/decorationDetail subpkg_service/modules/ 2>/dev/null || echo "装修详情页面不存在"
cp -r pages/index/service/modules/decorationPublish subpkg_service/modules/ 2>/dev/null || echo "发布装修页面不存在"
cp -r pages/index/service/modules/convenientDetail subpkg_service/modules/ 2>/dev/null || echo "便民服务详情页面不存在"
cp -r pages/index/service/modules/convenientPublish subpkg_service/modules/ 2>/dev/null || echo "发布服务页面不存在"
cp -r pages/index/service/modules/businessDetail subpkg_service/modules/ 2>/dev/null || echo "商务合作详情页面不存在"
cp -r pages/index/service/modules/businessPublish subpkg_service/modules/ 2>/dev/null || echo "发布合作页面不存在"

# 闲置相关页面迁移（除了index.vue）
echo "正在迁移闲置相关页面..."
cp -r pages/unused/free.vue subpkg_unused/ 2>/dev/null || echo "闲置专区页面不存在"
cp -r pages/unused/detailUnused subpkg_unused/
cp -r pages/unused/addUnused subpkg_unused/
cp -r pages/unused/payDetail.vue subpkg_unused/ 2>/dev/null || echo "订单确认页面不存在"
cp -r pages/unused/address.vue subpkg_unused/ 2>/dev/null || echo "收货地址页面不存在"

# 资讯相关页面迁移（除了index.vue）
echo "正在迁移资讯相关页面..."
cp -r pages/message/detailMessage subpkg_message/

# 用户相关页面迁移（除了index.vue）
echo "正在迁移用户相关页面..."
cp -r pages/user/collection subpkg_user/ 2>/dev/null || echo "收藏列表页面不存在"
cp -r pages/user/upvote subpkg_user/ 2>/dev/null || echo "点赞列表页面不存在"
cp -r pages/user/message subpkg_user/ 2>/dev/null || echo "消息页面不存在" 
cp -r pages/user/activity subpkg_user/ 2>/dev/null || echo "活动页面不存在"
cp -r pages/user/publish subpkg_user/ 2>/dev/null || echo "发布页面不存在"
cp -r pages/user/trading subpkg_user/ 2>/dev/null || echo "交易记录页面不存在"
cp -r pages/user/feedback subpkg_user/ 2>/dev/null || echo "意见反馈页面不存在"
cp -r pages/user/chat subpkg_user/ 2>/dev/null || echo "聊天页面不存在"
cp -r pages/user/editInfo.vue subpkg_user/ 2>/dev/null || echo "编辑资料页面不存在"
cp -r pages/user/myRelease subpkg_user/ 2>/dev/null || echo "我的发布页面不存在"
cp -r pages/user/myCollection subpkg_user/ 2>/dev/null || echo "我的收藏页面不存在"
cp -r pages/user/contactUS subpkg_user/ 2>/dev/null || echo "联系客服页面不存在"
cp -r pages/user/myWallet subpkg_user/ 2>/dev/null || echo "我的钱包页面不存在"

# 创建必要的 static 目录
mkdir -p subpkg_service/static
mkdir -p subpkg_unused/static
mkdir -p subpkg_message/static
mkdir -p subpkg_user/static

echo "迁移完成！请检查新的目录结构。"