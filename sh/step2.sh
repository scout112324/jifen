#!/bin/bash

# 备份原始 pages.json
cp pages.json pages.json.bak

# 更新 pages.json
cat > pages.json << 'EOL'
{
	"easycom": {
		"^u-(.*)": "@/uni_modules/uview-ui/components/u-$1/u-$1.vue"
	},
	"tabBar": {
		"color": "#232624",
		"selectedColor": "#232624",
		"borderStyle": "black",
		"backgroundColor": "#ffffff",
		"fontSize": "20rpx",
		"list": [{
				"pagePath": "pages/index/index",
				"text": "首页",
				"iconPath": "static/tabbar/shouye.png",
				"selectedIconPath": "static/tabbar/shouye_set.png"
			},
			{
				"pagePath": "pages/unused/index",
				"text": "闲置",
				"iconPath": "static/tabbar/xianzhi.png",
				"selectedIconPath": "static/tabbar/xianzhi_set.png"
			},
			{
				"pagePath": "pages/message/index",
				"text": "资讯",
				"iconPath": "static/tabbar/zixun.png",
				"selectedIconPath": "static/tabbar/zixun_set.png"
			},
			{
				"pagePath": "pages/user/index",
				"text": "我的",
				"iconPath": "static/tabbar/wode.png",
				"selectedIconPath": "static/tabbar/wode_set.png"
			}
		]
	},
	"pages": [
		{
			"path": "pages/index/index",
			"style": {
				"enablePullDownRefresh": true,
				"navigationStyle": "custom",
				"navigationBarTextStyle": "black"
			}
		},
		{
			"path": "pages/unused/index",
			"style": {
				"navigationBarTitleText": "闲置交易",
				"enablePullDownRefresh": true,
				"navigationStyle": "custom",
				"navigationBarTextStyle": "black"
			}
		},
		{
			"path": "pages/message/index",
			"style": {
				"navigationBarTitleText": "资讯",
				"enablePullDownRefresh": true,
				"navigationStyle": "custom",
				"navigationBarTextStyle": "black"
			}
		},
		{
			"path": "pages/user/index",
			"style": {
				"navigationBarTitleText": "我的",
				"enablePullDownRefresh": false,
				"navigationStyle": "custom",
				"navigationBarTextStyle": "black"
			}
		}
	],
	"subPackages": [
		{
			"root": "subpkg_service",
			"pages": [
				{
					"path": "service",
					"style": {
						"navigationBarTitleText": "综合服务",
						"enablePullDownRefresh": false,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/serviceDetail/serviceDetail",
					"style": {
						"navigationBarTitleText": "综合服务详情",
						"enablePullDownRefresh": false,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "community",
					"style": {
						"navigationBarTitleText": "附近社群",
						"enablePullDownRefresh": false,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "partTime",
					"style": {
						"navigationBarTitleText": "兼职入口",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/partTimePublish/partTimePublish",
					"style": {
						"navigationBarTitleText": "发布兼职",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/partTimeDetail/partTimeDetail",
					"style": {
						"navigationBarTitleText": "兼职详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "houseTransfer",
					"style": {
						"navigationBarTitleText": "房屋转让",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/houseTransferDetail/houseTransferDetail",
					"style": {
						"navigationBarTitleText": "房屋转让详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/houseTransferPublish/houseTransferPublish",
					"style": {
						"navigationBarTitleText": "房屋转让",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "lookForPeople",
					"style": {
						"navigationBarTitleText": "寻人寻物",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/lookForPeopleDetail/lookForPeopleDetail",
					"style": {
						"navigationBarTitleText": "寻人寻物详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/lookForPeoplePublish/lookForPeoplePublish",
					"style": {
						"navigationBarTitleText": "发布寻物",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "intraCityActivity",
					"style": {
						"navigationBarTitleText": "同城活动",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/intraCityDetail/intraCityDetail",
					"style": {
						"navigationBarTitleText": "同城活动详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/intraCityPublish/intraCityPublish",
					"style": {
						"navigationBarTitleText": "同城活动",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "largeShipmentClearance",
					"style": {
						"navigationBarTitleText": "大件清运",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/largeShipmentDetail/largeShipmentDetail",
					"style": {
						"navigationBarTitleText": "大件清运详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "modules/largeShipmentPublish/largeShipmentPublish",
					"style": {
						"navigationBarTitleText": "大件清运",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "notice/notice",
					"style": {
						"navigationBarTitleText": "公告详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				}
			]
		},
		{
			"root": "subpkg_unused",
			"pages": [
				{
					"path": "free",
					"style": {
						"navigationBarTitleText": "闲置专区",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "detailUnused/detail",
					"style": {
						"navigationBarTitleText": "闲置详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "addUnused/addUnused",
					"style": {
						"navigationBarTitleText": "发布闲置",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "payDetail",
					"style": {
						"navigationBarTitleText": "订单确认",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "address",
					"style": {
						"navigationBarTitleText": "收货地址",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				}
			]
		},
		{
			"root": "subpkg_message",
			"pages": [
				{
					"path": "detailMessage/detail",
					"style": {
						"navigationBarTitleText": "资讯详情",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				}
			]
		},
		{
			"root": "subpkg_user",
			"pages": [
				{
					"path": "collection/collection",
					"style": {
						"navigationBarTitleText": "收藏列表",
						"enablePullDownRefresh": true,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "upvote/upvote",
					"style": {
						"navigationBarTitleText": "点赞列表",
						"enablePullDownRefresh": true,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "message/message",
					"style": {
						"navigationBarTitleText": "",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "activity/activity",
					"style": {
						"navigationBarTitleText": "我的活动",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "publish/publish",
					"style": {
						"navigationBarTitleText": "我的发布",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "trading/trading",
					"style": {
						"navigationBarTitleText": "交易记录",
						"enablePullDownRefresh": true,
						"navigationStyle": "custom",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "feedback/feedback",
					"style": {
						"navigationBarTitleText": "意见反馈",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				},
				{
					"path": "chat/chat",
					"style": {
						"navigationBarTitleText": "在线聊天",
						"enablePullDownRefresh": false,
						"navigationBarBackgroundColor": "#FBE64D",
						"navigationBarTextStyle": "black"
					}
				}
			]
		}
	],
	"globalStyle": {
		"navigationBarTextStyle": "black",
		"navigationBarTitleText": "uni-app",
		"navigationBarBackgroundColor": "#F8F8F8",
		"backgroundColor": "#F8F8F8",
		"onReachBottomDistance": 50
	},
	"preloadRule": {
		"pages/index/index": {
			"network": "all",
			"packages": ["subpkg_service"]
		},
		"pages/unused/index": {
			"network": "all",
			"packages": ["subpkg_unused"]
		},
		"pages/message/index": {
			"network": "all",
			"packages": ["subpkg_message"]
		},
		"pages/user/index": {
			"network": "all",
			"packages": ["subpkg_user"]
		}
	},
	"uniIdRouter": {}
}
EOL

echo "pages.json 配置更新完成!"