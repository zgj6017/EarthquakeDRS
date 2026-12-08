<template>
  <div class="home-container">
    <div class="page-header">
      <div class="header-left">
        <h1 class="page-title">全国地震灾害监测中心</h1>
        <p class="page-subtitle">实时监测全国地震活动分布与风险评估</p>
      </div>
      <div class="header-stats">
        <div class="stat-card">
          <span class="stat-icon">🌍</span>
          <div class="stat-info">
            <span class="stat-value">{{ totalEarthquakes }}</span>
            <span class="stat-label">本月地震总数</span>
          </div>
        </div>
        <div class="stat-card warning">
          <span class="stat-icon">⚠️</span>
          <div class="stat-info">
            <span class="stat-value">{{ highRiskProvinces }}</span>
            <span class="stat-label">高风险省份</span>
          </div>
        </div>
        <div class="stat-card success">
          <span class="stat-icon">🛡️</span>
          <div class="stat-info">
            <span class="stat-value">{{ drCoverage }}%</span>
            <span class="stat-label">灾备覆盖率</span>
          </div>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="map-section">
        <div class="section-header">
          <h2 class="section-title">
            <span class="title-icon">🗺️</span>
            全国地震风险分布地图
          </h2>
          <div class="map-legend">
            <span class="legend-title">风险等级</span>
            <div class="legend-items">
              <div class="legend-item">
                <span class="legend-color" style="background: #10b981;"></span>
                <span>低风险</span>
              </div>
              <div class="legend-item">
                <span class="legend-color" style="background: #3b82f6;"></span>
                <span>中低风险</span>
              </div>
              <div class="legend-item">
                <span class="legend-color" style="background: #f59e0b;"></span>
                <span>中高风险</span>
              </div>
              <div class="legend-item">
                <span class="legend-color" style="background: #ef4444;"></span>
                <span>高风险</span>
              </div>
              <div class="legend-item">
                <span class="legend-color" style="background: #991b1b;"></span>
                <span>极高风险</span>
              </div>
            </div>
          </div>
        </div>
        <div class="map-wrapper">
          <div ref="mapRef" class="map-container"></div>
          <div class="map-glow"></div>
        </div>
      </div>

      <div class="info-panel">
        <div class="panel-card selected-province">
          <div class="card-header">
            <h3>当前区域</h3>
            <span class="province-badge" :class="getRiskLevel(hoveredProvince?.probability)">
              {{ getRiskText(hoveredProvince?.probability) }}
            </span>
          </div>
          <div class="province-detail">
            <div class="province-name">
              <span class="province-icon">📍</span>
              {{ hoveredProvince?.name || '请悬停查看省份' }}
            </div>
            <div class="detail-grid">
              <div class="detail-item">
                <span class="detail-label">地震次数</span>
                <span class="detail-value earthquake">
                  <span class="value-icon">🌋</span>
                  {{ hoveredProvince?.earthquakeCount || 0 }} 次
                </span>
              </div>
              <div class="detail-item">
                <span class="detail-label">发生概率</span>
                <span class="detail-value probability" :class="getRiskLevel(hoveredProvince?.probability)">
                  <span class="value-icon">📊</span>
                  {{ hoveredProvince?.probability || 0 }}%
                </span>
              </div>
              <div class="detail-item">
                <span class="detail-label">最大震级</span>
                <span class="detail-value magnitude">
                  <span class="value-icon">📈</span>
                  {{ hoveredProvince?.maxMagnitude || 0 }} 级
                </span>
              </div>
              <div class="detail-item">
                <span class="detail-label">最近地震</span>
                <span class="detail-value recent">
                  <span class="value-icon">🕐</span>
                  {{ hoveredProvince?.lastEarthquake || '-' }}
                </span>
              </div>
            </div>
            <div class="risk-bar-wrapper">
              <span class="risk-bar-label">风险指数</span>
              <div class="risk-bar">
                <div 
                  class="risk-bar-fill" 
                  :style="{ width: (hoveredProvince?.probability || 0) + '%' }"
                  :class="getRiskLevel(hoveredProvince?.probability)"
                ></div>
              </div>
              <span class="risk-bar-value">{{ hoveredProvince?.probability || 0 }}%</span>
            </div>
          </div>
        </div>

        <div class="panel-card">
          <div class="card-header">
            <h3>高风险省份TOP5</h3>
            <span class="card-icon">🏆</span>
          </div>
          <div class="rank-list">
            <div 
              v-for="(province, index) in topRiskProvinces" 
              :key="province.name" 
              class="rank-item"
              :class="{ 'top-three': index < 3 }"
            >
              <span class="rank-number" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
              <div class="rank-info">
                <span class="rank-name">{{ province.name }}</span>
                <div class="rank-bar">
                  <div 
                    class="rank-bar-fill" 
                    :style="{ width: province.probability + '%' }"
                    :class="getRiskLevel(province.probability)"
                  ></div>
                </div>
              </div>
              <span class="rank-value" :class="getRiskLevel(province.probability)">
                {{ province.probability }}%
              </span>
            </div>
          </div>
        </div>

        <div class="panel-card">
          <div class="card-header">
            <h3>近7天地震趋势</h3>
            <span class="card-icon">📈</span>
          </div>
          <div ref="trendChartRef" class="trend-chart"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, markRaw } from 'vue'
import * as echarts from 'echarts'
import chinaJson from '@/assets/china.json'

const mapRef = ref(null)
const trendChartRef = ref(null)
let mapChart = null
let trendChart = null

const totalEarthquakes = ref(127)
const highRiskProvinces = ref(8)
const drCoverage = ref(94.5)

const hoveredProvince = ref(null)

const earthquakeData = [
  { name: '北京市', earthquakeCount: 12, probability: 45, maxMagnitude: 5.8, lastEarthquake: '2024-03-12' },
  { name: '天津市', earthquakeCount: 8, probability: 38, maxMagnitude: 5.2, lastEarthquake: '2024-02-28' },
  { name: '河北省', earthquakeCount: 35, probability: 72, maxMagnitude: 7.2, lastEarthquake: '2024-04-05' },
  { name: '山西省', earthquakeCount: 28, probability: 68, maxMagnitude: 6.9, lastEarthquake: '2024-03-22' },
  { name: '内蒙古自治区', earthquakeCount: 18, probability: 42, maxMagnitude: 5.5, lastEarthquake: '2024-01-15' },
  { name: '辽宁省', earthquakeCount: 15, probability: 35, maxMagnitude: 5.3, lastEarthquake: '2024-02-10' },
  { name: '吉林省', earthquakeCount: 10, probability: 28, maxMagnitude: 4.8, lastEarthquake: '2023-12-20' },
  { name: '黑龙江省', earthquakeCount: 8, probability: 22, maxMagnitude: 4.5, lastEarthquake: '2023-11-08' },
  { name: '上海市', earthquakeCount: 3, probability: 15, maxMagnitude: 3.2, lastEarthquake: '2023-09-15' },
  { name: '江苏省', earthquakeCount: 12, probability: 32, maxMagnitude: 5.0, lastEarthquake: '2024-01-28' },
  { name: '浙江省', earthquakeCount: 8, probability: 25, maxMagnitude: 4.2, lastEarthquake: '2023-10-22' },
  { name: '安徽省', earthquakeCount: 15, probability: 38, maxMagnitude: 5.5, lastEarthquake: '2024-02-18' },
  { name: '福建省', earthquakeCount: 22, probability: 55, maxMagnitude: 6.2, lastEarthquake: '2024-03-30' },
  { name: '江西省', earthquakeCount: 10, probability: 28, maxMagnitude: 4.5, lastEarthquake: '2023-11-25' },
  { name: '山东省', earthquakeCount: 25, probability: 58, maxMagnitude: 6.5, lastEarthquake: '2024-04-02' },
  { name: '河南省', earthquakeCount: 18, probability: 45, maxMagnitude: 5.8, lastEarthquake: '2024-02-05' },
  { name: '湖北省', earthquakeCount: 12, probability: 32, maxMagnitude: 4.9, lastEarthquake: '2023-12-10' },
  { name: '湖南省', earthquakeCount: 8, probability: 25, maxMagnitude: 4.2, lastEarthquake: '2023-10-08' },
  { name: '广东省', earthquakeCount: 20, probability: 48, maxMagnitude: 6.0, lastEarthquake: '2024-03-15' },
  { name: '广西壮族自治区', earthquakeCount: 15, probability: 38, maxMagnitude: 5.2, lastEarthquake: '2024-01-20' },
  { name: '海南省', earthquakeCount: 5, probability: 18, maxMagnitude: 3.8, lastEarthquake: '2023-08-12' },
  { name: '重庆市', earthquakeCount: 18, probability: 52, maxMagnitude: 6.0, lastEarthquake: '2024-03-25' },
  { name: '四川省', earthquakeCount: 68, probability: 88, maxMagnitude: 8.0, lastEarthquake: '2024-04-10' },
  { name: '贵州省', earthquakeCount: 22, probability: 55, maxMagnitude: 6.2, lastEarthquake: '2024-02-28' },
  { name: '云南省', earthquakeCount: 52, probability: 82, maxMagnitude: 7.5, lastEarthquake: '2024-04-08' },
  { name: '西藏自治区', earthquakeCount: 35, probability: 75, maxMagnitude: 7.2, lastEarthquake: '2024-03-18' },
  { name: '陕西省', earthquakeCount: 28, probability: 62, maxMagnitude: 6.8, lastEarthquake: '2024-03-05' },
  { name: '甘肃省', earthquakeCount: 42, probability: 78, maxMagnitude: 7.6, lastEarthquake: '2024-03-28' },
  { name: '青海省', earthquakeCount: 30, probability: 70, maxMagnitude: 7.0, lastEarthquake: '2024-02-15' },
  { name: '宁夏回族自治区', earthquakeCount: 25, probability: 60, maxMagnitude: 6.5, lastEarthquake: '2024-01-30' },
  { name: '新疆维吾尔自治区', earthquakeCount: 58, probability: 85, maxMagnitude: 7.8, lastEarthquake: '2024-04-12' },
  { name: '台湾省', earthquakeCount: 45, probability: 78, maxMagnitude: 7.4, lastEarthquake: '2024-04-03' },
  { name: '香港特别行政区', earthquakeCount: 2, probability: 12, maxMagnitude: 2.8, lastEarthquake: '2023-07-20' },
  { name: '澳门特别行政区', earthquakeCount: 1, probability: 8, maxMagnitude: 2.5, lastEarthquake: '2023-06-10' }
]

const topRiskProvinces = computed(() => {
  return [...earthquakeData]
    .sort((a, b) => b.probability - a.probability)
    .slice(0, 5)
})

const getRiskLevel = (probability) => {
  if (!probability) return 'low'
  if (probability >= 80) return 'extreme'
  if (probability >= 60) return 'high'
  if (probability >= 40) return 'medium-high'
  if (probability >= 25) return 'medium-low'
  return 'low'
}

const getRiskText = (probability) => {
  if (!probability) return '未知'
  if (probability >= 80) return '极高风险'
  if (probability >= 60) return '高风险'
  if (probability >= 40) return '中高风险'
  if (probability >= 25) return '中低风险'
  return '低风险'
}

const getRiskColor = (probability) => {
  const level = getRiskLevel(probability)
  const colors = {
    'low': '#10b981',
    'medium-low': '#3b82f6',
    'medium-high': '#f59e0b',
    'high': '#ef4444',
    'extreme': '#991b1b'
  }
  return colors[level] || '#10b981'
}

const initMap = () => {
  if (!mapRef.value) return
  
  mapChart = echarts.init(mapRef.value)
  echarts.registerMap('china', markRaw(chinaJson))
  
  const mapData = earthquakeData.map(item => ({
    name: item.name,
    value: item.probability,
    earthquakeCount: item.earthquakeCount,
    maxMagnitude: item.maxMagnitude,
    lastEarthquake: item.lastEarthquake
  }))
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      show: false
    },
    geo: {
      map: 'china',
      roam: false,
      zoom: 1.15,
      center: [105, 36],
      label: {
        show: false
      },
      itemStyle: {
        areaColor: '#0a1628',
        borderColor: '#1e40af',
        borderWidth: 1,
        shadowColor: 'rgba(0, 212, 255, 0.4)',
        shadowBlur: 20,
        shadowOffsetY: 12
      },
      emphasis: {
        itemStyle: {
          areaColor: '#1e3a5f',
          borderColor: '#00d4ff',
          borderWidth: 2
        },
        label: {
          show: false
        }
      },
      select: {
        itemStyle: {
          areaColor: '#1e3a5f',
          borderColor: '#00d4ff',
          borderWidth: 2
        },
        label: {
          show: false
        }
      }
    },
    series: [
      {
        name: '地震风险',
        type: 'map',
        map: 'china',
        geoIndex: 0,
        data: mapData,
        label: {
          show: false
        },
        itemStyle: {
          areaColor: (params) => {
            const data = mapData.find(d => d.name === params.name)
            return data ? getRiskColor(data.value) + '55' : '#0a1628'
          },
          borderColor: '#1e40af',
          borderWidth: 0.8
        },
        emphasis: {
          itemStyle: {
            areaColor: (params) => {
              const data = mapData.find(d => d.name === params.name)
              return data ? getRiskColor(data.value) : '#1e3a5f'
            },
            borderColor: '#00d4ff',
            borderWidth: 2,
            shadowColor: 'rgba(0, 212, 255, 0.6)',
            shadowBlur: 25
          },
          label: {
            show: true,
            color: '#fff',
            fontSize: 13,
            fontWeight: 'bold',
            textShadowColor: '#000',
            textShadowBlur: 4
          }
        }
      },
      {
        name: '地震点',
        type: 'effectScatter',
        coordinateSystem: 'geo',
        rippleEffect: {
          brushType: 'stroke',
          scale: 3,
          period: 3
        },
        symbolSize: (val) => {
          const data = earthquakeData.find(d => d.name === val[2])
          if (data) {
            if (data.probability >= 70) return 12
            if (data.probability >= 50) return 9
            return 6
          }
          return 6
        },
        itemStyle: {
          color: (params) => {
            const data = earthquakeData.find(d => d.name === params.data.name)
            return data ? getRiskColor(data.probability) : '#10b981'
          },
          shadowBlur: 10,
          shadowColor: (params) => {
            const data = earthquakeData.find(d => d.name === params.data.name)
            return data ? getRiskColor(data.probability) : '#10b981'
          }
        },
        data: [
          { name: '石家庄', value: [114.5, 38.0, '河北省'] },
          { name: '太原', value: [112.5, 37.9, '山西省'] },
          { name: '济南', value: [117.0, 36.7, '山东省'] },
          { name: '西安', value: [108.9, 34.3, '陕西省'] },
          { name: '兰州', value: [103.8, 36.1, '甘肃省'] },
          { name: '西宁', value: [101.8, 36.6, '青海省'] },
          { name: '银川', value: [106.3, 38.5, '宁夏回族自治区'] },
          { name: '乌鲁木齐', value: [87.6, 43.8, '新疆维吾尔自治区'] },
          { name: '拉萨', value: [91.1, 29.7, '西藏自治区'] },
          { name: '昆明', value: [102.7, 25.0, '云南省'] },
          { name: '成都', value: [104.1, 30.7, '四川省'] },
          { name: '贵阳', value: [106.7, 26.6, '贵州省'] },
          { name: '重庆', value: [106.5, 29.5, '重庆市'] },
          { name: '福州', value: [119.3, 26.1, '福建省'] },
          { name: '台北', value: [121.5, 25.0, '台湾省'] },
          { name: '广州', value: [113.3, 23.1, '广东省'] },
          { name: '郑州', value: [113.6, 34.8, '河南省'] },
          { name: '北京', value: [116.4, 39.9, '北京市'] }
        ]
      }
    ]
  }
  
  mapChart.setOption(option)
  
  mapChart.on('mouseover', (params) => {
    if (params.componentType === 'series' && params.seriesType === 'map') {
      const data = earthquakeData.find(d => d.name === params.name)
      if (data) {
        hoveredProvince.value = data
      }
    }
  })
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  const option = {
    backgroundColor: 'transparent',
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(15, 23, 42, 0.95)',
      borderColor: '#1890ff',
      borderWidth: 1,
      textStyle: {
        color: '#fff'
      },
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'category',
      data: ['4月6日', '4月7日', '4月8日', '4月9日', '4月10日', '4月11日', '4月12日'],
      axisLine: {
        lineStyle: {
          color: '#2d3a4f'
        }
      },
      axisLabel: {
        color: '#5a6b8a',
        fontSize: 10
      },
      axisTick: {
        show: false
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      axisTick: {
        show: false
      },
      axisLabel: {
        color: '#5a6b8a',
        fontSize: 10
      },
      splitLine: {
        lineStyle: {
          color: '#1e293b',
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: '地震次数',
        type: 'bar',
        data: [8, 12, 15, 10, 18, 22, 15],
        barWidth: '50%',
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#00d4ff' },
            { offset: 1, color: 'rgba(0, 212, 255, 0.2)' }
          ])
        },
        emphasis: {
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#ff6b35' },
              { offset: 1, color: 'rgba(255, 107, 53, 0.2)' }
            ])
          }
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

const handleResize = () => {
  mapChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  initMap()
  initTrendChart()
  hoveredProvince.value = earthquakeData.find(d => d.name === '四川省')
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  mapChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.9) 0%, rgba(30, 41, 59, 0.9) 100%);
  border-radius: 16px;
  border: 1px solid rgba(0, 212, 255, 0.2);
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #00d4ff, #0066ff, #00d4ff);
}

.header-left h1 {
  font-size: 26px;
  font-weight: 700;
  background: linear-gradient(135deg, #00d4ff 0%, #0066ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 6px;
}

.header-left p {
  color: #5a6b8a;
  font-size: 13px;
}

.header-stats {
  display: flex;
  gap: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  background: rgba(0, 212, 255, 0.05);
  border: 1px solid rgba(0, 212, 255, 0.2);
  border-radius: 12px;
}

.stat-card.warning {
  background: rgba(245, 158, 11, 0.05);
  border-color: rgba(245, 158, 11, 0.2);
}

.stat-card.success {
  background: rgba(16, 185, 129, 0.05);
  border-color: rgba(16, 185, 129, 0.2);
}

.stat-icon {
  font-size: 28px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #00d4ff;
  font-family: 'Orbitron', monospace;
}

.stat-card.warning .stat-value {
  color: #f59e0b;
}

.stat-card.success .stat-value {
  color: #10b981;
}

.stat-label {
  font-size: 11px;
  color: #5a6b8a;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}

.map-section {
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.9) 0%, rgba(30, 41, 59, 0.9) 100%);
  border-radius: 16px;
  border: 1px solid rgba(0, 212, 255, 0.15);
  padding: 20px;
  position: relative;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #e8edf5;
}

.title-icon {
  font-size: 22px;
}

.map-legend {
  background: rgba(0, 0, 0, 0.3);
  padding: 12px 16px;
  border-radius: 10px;
  border: 1px solid rgba(0, 212, 255, 0.1);
}

.legend-title {
  font-size: 12px;
  color: #5a6b8a;
  margin-bottom: 8px;
  display: block;
}

.legend-items {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #8b9dc3;
}

.legend-color {
  width: 14px;
  height: 14px;
  border-radius: 3px;
}

.map-wrapper {
  position: relative;
  width: 100%;
  height: 600px;
}

.map-container {
  width: 100%;
  height: 100%;
  position: relative;
  z-index: 2;
}

.map-glow {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 20px;
  background: radial-gradient(ellipse at center, rgba(0, 212, 255, 0.3) 0%, transparent 70%);
  filter: blur(12px);
  z-index: 1;
}

.info-panel {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.panel-card {
  background: linear-gradient(135deg, rgba(15, 23, 42, 0.9) 0%, rgba(30, 41, 59, 0.9) 100%);
  border-radius: 16px;
  border: 1px solid rgba(0, 212, 255, 0.15);
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #e8edf5;
}

.card-icon {
  font-size: 20px;
}

.selected-province .card-header {
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(0, 212, 255, 0.1);
  margin-bottom: 16px;
}

.province-badge {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.province-badge.low {
  background: rgba(16, 185, 129, 0.2);
  color: #10b981;
  border: 1px solid #10b981;
}

.province-badge.medium-low {
  background: rgba(59, 130, 246, 0.2);
  color: #3b82f6;
  border: 1px solid #3b82f6;
}

.province-badge.medium-high {
  background: rgba(245, 158, 11, 0.2);
  color: #f59e0b;
  border: 1px solid #f59e0b;
}

.province-badge.high {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
  border: 1px solid #ef4444;
}

.province-badge.extreme {
  background: rgba(153, 27, 27, 0.3);
  color: #dc2626;
  border: 1px solid #dc2626;
}

.province-detail {
  padding: 0 4px;
}

.province-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 20px;
}

.province-icon {
  font-size: 24px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 20px;
}

.detail-item {
  background: rgba(0, 0, 0, 0.2);
  padding: 12px;
  border-radius: 10px;
  border: 1px solid rgba(0, 212, 255, 0.1);
}

.detail-label {
  display: block;
  font-size: 11px;
  color: #5a6b8a;
  margin-bottom: 6px;
}

.detail-value {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 16px;
  font-weight: 600;
  color: #e8edf5;
}

.value-icon {
  font-size: 14px;
}

.detail-value.earthquake {
  color: #f59e0b;
}

.detail-value.magnitude {
  color: #ef4444;
}

.detail-value.recent {
  color: #8b9dc3;
  font-size: 13px;
}

.detail-value.low {
  color: #10b981;
}

.detail-value.medium-low {
  color: #3b82f6;
}

.detail-value.medium-high {
  color: #f59e0b;
}

.detail-value.high {
  color: #ef4444;
}

.detail-value.extreme {
  color: #dc2626;
}

.risk-bar-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.risk-bar-label {
  font-size: 12px;
  color: #5a6b8a;
  white-space: nowrap;
}

.risk-bar {
  flex: 1;
  height: 8px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 4px;
  overflow: hidden;
}

.risk-bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.5s ease;
}

.risk-bar-fill.low {
  background: linear-gradient(90deg, #10b981, #34d399);
}

.risk-bar-fill.medium-low {
  background: linear-gradient(90deg, #3b82f6, #60a5fa);
}

.risk-bar-fill.medium-high {
  background: linear-gradient(90deg, #f59e0b, #fbbf24);
}

.risk-bar-fill.high {
  background: linear-gradient(90deg, #ef4444, #f87171);
}

.risk-bar-fill.extreme {
  background: linear-gradient(90deg, #991b1b, #dc2626);
}

.risk-bar-value {
  font-size: 14px;
  font-weight: 600;
  color: #00d4ff;
  min-width: 45px;
  text-align: right;
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 10px;
  border: 1px solid rgba(0, 212, 255, 0.08);
  transition: all 0.3s ease;
}

.rank-item:hover {
  border-color: rgba(0, 212, 255, 0.3);
  transform: translateX(4px);
}

.rank-item.top-three {
  background: rgba(0, 212, 255, 0.05);
  border-color: rgba(0, 212, 255, 0.15);
}

.rank-number {
  width: 24px;
  height: 24px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 700;
  background: rgba(0, 0, 0, 0.3);
  color: #5a6b8a;
}

.rank-1 {
  background: linear-gradient(135deg, #ffd700, #ff8c00);
  color: #000;
}

.rank-2 {
  background: linear-gradient(135deg, #c0c0c0, #808080);
  color: #000;
}

.rank-3 {
  background: linear-gradient(135deg, #cd7f32, #8b4513);
  color: #fff;
}

.rank-info {
  flex: 1;
}

.rank-name {
  display: block;
  font-size: 13px;
  color: #e8edf5;
  margin-bottom: 6px;
  font-weight: 500;
}

.rank-bar {
  height: 4px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 2px;
  overflow: hidden;
}

.rank-bar-fill {
  height: 100%;
  border-radius: 2px;
}

.rank-bar-fill.low {
  background: #10b981;
}

.rank-bar-fill.medium-low {
  background: #3b82f6;
}

.rank-bar-fill.medium-high {
  background: #f59e0b;
}

.rank-bar-fill.high {
  background: #ef4444;
}

.rank-bar-fill.extreme {
  background: #dc2626;
}

.rank-value {
  font-size: 14px;
  font-weight: 600;
  min-width: 45px;
  text-align: right;
}

.rank-value.low {
  color: #10b981;
}

.rank-value.medium-low {
  color: #3b82f6;
}

.rank-value.medium-high {
  color: #f59e0b;
}

.rank-value.high {
  color: #ef4444;
}

.rank-value.extreme {
  color: #dc2626;
}

.trend-chart {
  width: 100%;
  height: 160px;
}

@media (max-width: 1400px) {
  .main-content {
    grid-template-columns: 1fr 340px;
  }
  
  .map-wrapper {
    height: 500px;
  }
}

@media (max-width: 1100px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .map-wrapper {
    height: 450px;
  }
}
</style>