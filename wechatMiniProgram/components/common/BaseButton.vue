<template>
  <button 
    class="base-button"
    :class="[type, size]"
    @click="handleClick"
  >
    <slot></slot>
  </button>
</template>

<script>
export default {
  name: 'BaseButton',
  props: {
    type: {
      type: String,
      default: 'primary'
    },
    size: {
      type: String,
      default: 'normal'
    }
  },
  methods: {
    handleClick() {
      this.$emit('click')
    }
  }
}
</script>

<style lang="scss">
.base-button {
  padding: 10px 20px;
  border-radius: 4px;
  font-size: 14px;
  
  &.primary {
    background-color: #007AFF;
    color: #FFFFFF;
  }
  
  &.normal {
    padding: 10px 20px;
  }
  
  &.small {
    padding: 6px 12px;
    font-size: 12px;
  }
}
</style> 