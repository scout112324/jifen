<script>
	import {
		ensureLogin
	} from '@/common/miniApi.js';

	export default {
		onLaunch: function() {
			ensureLogin().catch(() => {
				uni.showToast({
					title: '登录服务暂不可用',
					icon: 'none'
				});
			});
		},

		onShow: function() {

		},
		onHide: function() {

		},
		methods: {}
	}
</script>

<style lang="scss">
	@import "./app.scss";
</style>
