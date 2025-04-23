<script>
	import {
		getArea
	} from "@/api/common.js"
	import store from '@/store/index.js';
	export default {
		onLaunch: function() {

		},

		onShow: function() {
			// 删除此处的位置权限申请代码
		},
		onHide: function() {

		}
	}
</script>

<style lang="scss">
	/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
	@import "@/uni_modules/uview-ui/index.scss";
	/*每个页面公共css */
	@import "./app.scss";
</style>