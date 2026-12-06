<template><div ref="el" :style="{height: height}"></div></template>
<script setup>
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import * as echarts from 'echarts'
const props = defineProps({ option: { type: Object, required: true }, height: { type: String, default: '320px' } })
const el = ref(null)
let chart = null
const palette = ['#9BCFD8', '#C6EAE5', '#D7DDF4', '#627C91', '#F0FBF8', '#7FBBC8', '#DCECD7', '#C3CFE8']
function render() {
  if (!el.value) return
  if (!chart) chart = echarts.init(el.value)
  chart.setOption({ color: palette, ...props.option }, true)
}
onMounted(() => { render(); window.addEventListener('resize', render) })
onBeforeUnmount(() => { window.removeEventListener('resize', render); chart?.dispose() })
watch(() => props.option, render, { deep: true })
</script>
