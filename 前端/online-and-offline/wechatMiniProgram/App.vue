<script>
	import {
		getArea
	} from "@/api/common.js"
	import store from '@/store/index.js';
	export default {
		onLaunch: function() {
			// 初始化逻辑
		},
		onShow: function() {
			// 其他初始化逻辑
		},
		onHide: function() {
			// 清理逻辑
		}
	}
</script>

<style lang="scss">
	/* 注意要写在第一行，同时给style标签加入lang="scss"属性 */
	@import "@/uni_modules/uview-ui/index.scss";
	/*每个页面公共css */
	@import "./app.scss";
</style>