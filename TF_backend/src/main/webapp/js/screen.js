// screen.js - 智慧农业监测大屏页面脚本

new Vue({
    el: '#app',
    data: {
        greenhouses: [],
        loading: true,
        error: '',
        chart: null,
        greenhouseStatusChart: null,
        showPieOnHover: false,    // 鼠标悬停时显示饼图
        isPieChartMode: false,     // 点击切换的饼图模式
        showTempChartOnHover: false, // 鼠标悬停时显示温度折线图
        isTempChartMode: false,     // 点击切换的温度折线图模式
        tempChart: null,             // 温度折线图实例
        showHumidityChartOnHover: false, // 鼠标悬停时显示湿度折线图
        isHumidityChartMode: false,     // 点击切换的湿度折线图模式
        humidityChart: null,             // 湿度折线图实例
        showCO2ChartOnHover: false, // 鼠标悬停时显示CO2折线图
        isCO2ChartMode: false,     // 点击切换的CO2折线图模式
        co2Chart: null,             // CO2折线图实例
        showLightChartOnHover: false, // 鼠标悬停时显示光照折线图
        isLightChartMode: false,     // 点击切换的光照折线图模式
        lightChart: null,             // 光照折线图实例
        enlargedCardIndex: -1         // 当前放大的卡片索引
    },
    computed: {
        // 计算统计数据
        activeCount() {
            return this.greenhouses.filter(gh => gh.status === 'OPEN').length;
        },
        inactiveCount() {
            return this.greenhouses.filter(gh => gh.status !== 'OPEN').length;
        },
        // 温度统计
        avgTemp() {
            const temps = this.greenhouses
                .map(gh => {
                    const temp = gh.environment?.temp || gh.environment?.en_temp || 0;
                    return parseFloat(temp) || 0;
                });
            return temps.length ? temps.reduce((a, b) => a + b, 0) / temps.length : 0;
        },
        maxTemp() {
            const temps = this.greenhouses
                .map(gh => {
                    const temp = gh.environment?.temp || gh.environment?.en_temp || 0;
                    return parseFloat(temp) || 0;
                });
            return temps.length ? Math.max(...temps) : 0;
        },
        minTemp() {
            const temps = this.greenhouses
                .map(gh => {
                    const temp = gh.environment?.temp || gh.environment?.en_temp || 0;
                    return parseFloat(temp) || 0;
                });
            return temps.length ? Math.min(...temps) : 0;
        },
        // 湿度统计
        avgHumidity() {
            const hums = this.greenhouses
                .map(gh => {
                    const hum = gh.environment?.hum || gh.environment?.en_hum || 0;
                    return parseFloat(hum) || 0;
                });
            return hums.length ? hums.reduce((a, b) => a + b, 0) / hums.length : 0;
        },
        maxHumidity() {
            const hums = this.greenhouses
                .map(gh => {
                    const hum = gh.environment?.hum || gh.environment?.en_hum || 0;
                    return parseFloat(hum) || 0;
                });
            return hums.length ? Math.max(...hums) : 0;
        },
        minHumidity() {
            const hums = this.greenhouses
                .map(gh => {
                    const hum = gh.environment?.hum || gh.environment?.en_hum || 0;
                    return parseFloat(hum) || 0;
                });
            return hums.length ? Math.min(...hums) : 0;
        },
        // CO2统计
        avgCO2() {
            const co2s = this.greenhouses
                .map(gh => {
                    const co2 = gh.environment?.co2 || gh.environment?.en_co2 || 0;
                    return parseFloat(co2) || 0;
                });
            return co2s.length ? co2s.reduce((a, b) => a + b, 0) / co2s.length : 0;
        },
        maxCO2() {
            const co2s = this.greenhouses
                .map(gh => {
                    const co2 = gh.environment?.co2 || gh.environment?.en_co2 || 0;
                    return parseFloat(co2) || 0;
                });
            return co2s.length ? Math.max(...co2s) : 0;
        },
        minCO2() {
            const co2s = this.greenhouses
                .map(gh => {
                    const co2 = gh.environment?.co2 || gh.environment?.en_co2 || 0;
                    return parseFloat(co2) || 0;
                });
            return co2s.length ? Math.min(...co2s) : 0;
        },
        // 光照统计
        avgLight() {
            const lights = this.greenhouses
                .map(gh => {
                    const light = gh.environment?.light || gh.environment?.en_light || 0;
                    return parseFloat(light) || 0;
                });
            return lights.length ? lights.reduce((a, b) => a + b, 0) / lights.length : 0;
        },
        maxLight() {
            const lights = this.greenhouses
                .map(gh => {
                    const light = gh.environment?.light || gh.environment?.en_light || 0;
                    return parseFloat(light) || 0;
                });
            return lights.length ? Math.max(...lights) : 0;
        },
        minLight() {
            const lights = this.greenhouses
                .map(gh => {
                    const light = gh.environment?.light || gh.environment?.en_light || 0;
                    return parseFloat(light) || 0;
                });
            return lights.length ? Math.min(...lights) : 0;
        }
    },
    mounted() {
        this.fetchData();
        // 每30秒自动刷新一次数据
        setInterval(this.fetchData, 30000);
    },
    methods: {
        async fetchData() {
            this.loading = true;
            this.error = '';

            try {
                const response = await axios.get('../GreHou/getAllGreenHouse');
                this.greenhouses = response.data;

                // 为每个大棚获取最新的环境数据
                for (let i = 0; i < this.greenhouses.length; i++) {
                    const greenhouse = this.greenhouses[i];
                    try {
                        const envResponse = await axios.get(`../Envi/getNewEnviByGreHouId/${greenhouse.id}`);
                        greenhouse.environment = envResponse.data;
                    } catch (envErr) {
                        console.warn(`获取大棚 ${greenhouse.id} 环境数据失败:`, envErr);
                        // 如果获取环境数据失败，使用默认值
                        greenhouse.environment = {
                            temp: 0,
                            hum: 0,
                            co2: 0,
                            light: 0
                        };
                    }
                }

                this.$nextTick(() => {
                    // 根据当前显示模式初始化相应的图表
                    // 如果当前是饼图模式，则初始化饼图
                    if (this.isPieChartMode) {
                        this.initGreenhouseStatusChart();
                        // 如果当前是悬停显示饼图模式，则初始化饼图
                    } else if (this.showPieOnHover) {
                        this.initGreenhouseStatusChart();
                        // 否则显示数字统计
                    } else {
                        this.initChart();
                    }
                });
            } catch (err) {
                console.error('获取数据失败:', err);
                this.error = '获取数据失败，请检查网络连接或稍后重试';
            } finally {
                this.loading = false;
            }
        },

        refreshData() {
            this.fetchData();
        },

        initChart() {
            // 初始化图表
            const chartDom = document.getElementById('environmentChart');
            if (!chartDom) return;

            if (this.chart) {
                this.chart.dispose();
            }

            this.chart = echarts.init(chartDom);

            // 准备图表数据
            const names = this.greenhouses.map(gh => gh.id); // 使用大棚ID作为x轴
            const temps = this.greenhouses.map(gh => gh.environment?.temp || 0);
            const hums = this.greenhouses.map(gh => gh.environment?.hum || 0);
            const co2s = this.greenhouses.map(gh => gh.environment?.co2 || 0);

            const option = {
                tooltip: {
                    trigger: 'axis',
                    formatter: (params) => {
                        const dataIndex = params[0].dataIndex;
                        const greenhouse = this.greenhouses[dataIndex];
                        let result = greenhouse.name;
                        params.forEach(param => {
                            result += `<br/>${param.seriesName}: ${param.value}`;
                            if (param.seriesName.includes('温度')) result += '°C';
                            else if (param.seriesName.includes('湿度')) result += '%';
                            else if (param.seriesName.includes('CO₂')) result += 'ppm';
                        });
                        return result;
                    }
                },
                legend: {
                    data: ['温度(°C)', '湿度(%)', 'CO₂(ppm)'],
                    textStyle: {
                        color: '#fff'
                    }
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        color: '#fff',
                        interval: 0  // 显示所有标签
                    }
                },
                grid: {
                    left: '10%',
                    right: '10%',
                    bottom: '15%',
                    top: '10%',
                    containLabel: true
                },
                yAxis: [
                    {
                        type: 'value',
                        name: '温度/湿度',
                        position: 'left',
                        axisLabel: {
                            color: '#fff',
                            interval: 'auto',
                            formatter: '{value}'
                        },
                        min: 0  // 设置最小值为0
                    },
                    {
                        type: 'value',
                        name: 'CO₂',
                        position: 'right',
                        axisLabel: {
                            color: '#fff',
                            interval: 'auto',
                            formatter: '{value}'
                        },
                        min: 0  // 设置最小值为0
                    }
                ],
                series: [
                    {
                        name: '温度(°C)',
                        type: 'bar',
                        data: temps,
                        itemStyle: {
                            color: '#ff7f50'
                        }
                    },
                    {
                        name: '湿度(%)',
                        type: 'bar',
                        data: hums,
                        itemStyle: {
                            color: '#87cefa'
                        }
                    },
                    {
                        name: 'CO₂(ppm)',
                        type: 'line',
                        yAxisIndex: 1,
                        data: co2s,
                        itemStyle: {
                            color: '#da70d6'
                        }
                    }
                ]
            };

            this.chart.setOption(option);
        },

        initGreenhouseStatusChart() {
            const chartDom = document.getElementById('greenhouseStatusChart');
            if (!chartDom) return;

            if (this.greenhouseStatusChart) {
                this.greenhouseStatusChart.dispose();
            }

            this.greenhouseStatusChart = echarts.init(chartDom);

            const pieData = [
                { value: this.activeCount, name: '运行中', itemStyle: { color: '#52c41a' } },
                { value: this.inactiveCount, name: '未使用', itemStyle: { color: '#f5222d' } }
            ];

            const option = {
                tooltip: {
                    trigger: 'item',
                    formatter: '{a} <br/>{b}: {c} ({d}%)'
                },
                legend: {
                    orient: 'vertical',
                    left: 'left',
                    textStyle: {
                        color: '#fff',
                        fontSize: 12
                    }
                },
                series: [
                    {
                        name: '大棚状态',
                        type: 'pie',
                        radius: ['40%', '70%'],
                        avoidLabelOverlap: false,
                        itemStyle: {
                            borderRadius: 10,
                            borderColor: '#fff',
                            borderWidth: 2
                        },
                        label: {
                            show: true,
                            formatter: '{b}: {c}\n({d}%)',
                            color: '#fff',
                            fontSize: 10
                        },
                        emphasis: {
                            label: {
                                show: true,
                                fontSize: '14',
                                fontWeight: 'bold'
                            }
                        },
                        labelLine: {
                            show: true
                        },
                        data: pieData
                    }
                ]
            };

            this.greenhouseStatusChart.setOption(option);
        },


        handleMouseEnter() {
            if (!this.isPieChartMode) {
                this.enlargedCardIndex = 0; // 设置大棚统计卡片为放大状态
                this.showPieOnHover = true;
                this.$nextTick(() => {
                    this.initGreenhouseStatusChart();
                });
            }
        },

        handleMouseLeave() {
            // 只有在非点击切换模式下才响应鼠标离开事件
            if (!this.isPieChartMode) {
                this.enlargedCardIndex = -1; // 重置放大状态
                this.showPieOnHover = false;
                this.$nextTick(() => {
                    this.initChart();
                });
            }
        },


        handleTempMouseEnter() {
            if (!this.isTempChartMode) {
                this.enlargedCardIndex = 1; // 设置温度监控卡片为放大状态
                this.showTempChartOnHover = true;
                this.$nextTick(() => {
                    this.initTemperatureChart();
                });
            }
        },

        handleTempMouseLeave() {
            // 只有在非点击切换模式下才响应鼠标离开事件
            if (!this.isTempChartMode) {
                this.enlargedCardIndex = -1; // 重置放大状态
                this.showTempChartOnHover = false;
                this.$nextTick(() => {
                    this.initChart();
                });
            }
        },

        toggleTempChartDisplay() {
            this.isTempChartMode = !this.isTempChartMode;
            // 重置悬停状态，避免冲突
            this.showTempChartOnHover = false;
            this.enlargedCardIndex = -1; // 重置放大状态
            this.$nextTick(() => {
                if (this.isTempChartMode) {
                    this.initTemperatureChart();
                } else {
                    this.initChart();
                }
            });
        },

        initTemperatureChart() {
            const chartDom = document.getElementById('temperatureChart');
            if (!chartDom) return;

            if (this.tempChart) {
                this.tempChart.dispose();
            }

            this.tempChart = echarts.init(chartDom);

            // 准备温度数据
            const names = this.greenhouses.map(gh => gh.id); // 使用大棚ID作为x轴
            const temps = this.greenhouses.map(gh => {
                const temp = gh.environment?.temp || gh.environment?.en_temp || 0;
                return parseFloat(temp) || 0;
            });

            const option = {
                tooltip: {
                    trigger: 'axis',
                    formatter: (params) => {
                        const dataIndex = params[0].dataIndex;
                        const greenhouse = this.greenhouses[dataIndex];
                        return `${greenhouse.name}<br/>温度: ${params[0].value}°C`;
                    }
                },
                grid: {
                    left: '5%',
                    right: '5%',
                    bottom: '10%',
                    top: '10%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 0  // 显示所有标签
                    }
                },
                yAxis: {
                    type: 'value',
                    name: '温度 (°C)',
                    nameLocation: 'end',
                    nameGap: 5,  // 减少名称与轴之间的距离
                    nameTextStyle: {
                        fontSize: 10
                    },
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 'auto',
                        formatter: '{value}'
                    }
                },
                series: [{
                    data: temps,
                    type: 'line',
                    smooth: true,
                    itemStyle: {
                        color: '#ff7f50'
                    },
                    lineStyle: {
                        color: '#ff7f50',
                        width: 2
                    },
                    areaStyle: {
                        color: {
                            type: 'linear',
                            x: 0,
                            y: 0,
                            x2: 0,
                            y2: 1,
                            colorStops: [{
                                offset: 0,
                                color: 'rgba(255, 127, 80, 0.3)'
                            }, {
                                offset: 1,
                                color: 'rgba(255, 127, 80, 0.05)'
                            }]
                        }
                    }
                }]
            };

            this.tempChart.setOption(option);
        },

        handleHumidityMouseEnter() {
            if (!this.isHumidityChartMode) {
                this.enlargedCardIndex = 2; // 设置湿度监控卡片为放大状态
                this.showHumidityChartOnHover = true;
                this.$nextTick(() => {
                    this.initHumidityChart();
                });
            }
        },

        handleHumidityMouseLeave() {
            // 只有在非点击切换模式下才响应鼠标离开事件
            if (!this.isHumidityChartMode) {
                this.enlargedCardIndex = -1; // 重置放大状态
                this.showHumidityChartOnHover = false;
                this.$nextTick(() => {
                    this.initChart();
                });
            }
        },

        toggleHumidityChartDisplay() {
            this.isHumidityChartMode = !this.isHumidityChartMode;
            // 重置悬停状态，避免冲突
            this.showHumidityChartOnHover = false;
            this.enlargedCardIndex = -1; // 重置放大状态
            this.$nextTick(() => {
                if (this.isHumidityChartMode) {
                    this.initHumidityChart();
                } else {
                    this.initChart();
                }
            });
        },

        initHumidityChart() {
            const chartDom = document.getElementById('humidityChart');
            if (!chartDom) return;

            if (this.humidityChart) {
                this.humidityChart.dispose();
            }

            this.humidityChart = echarts.init(chartDom);

            // 准备湿度数据
            const names = this.greenhouses.map(gh => gh.id); // 使用大棚ID作为x轴
            const hums = this.greenhouses.map(gh => {
                const hum = gh.environment?.hum || gh.environment?.en_hum || 0;
                return parseFloat(hum) || 0;
            });

            const option = {
                tooltip: {
                    trigger: 'axis',
                    formatter: (params) => {
                        const dataIndex = params[0].dataIndex;
                        const greenhouse = this.greenhouses[dataIndex];
                        return `${greenhouse.name}<br/>湿度: ${params[0].value}%`;
                    }
                },
                grid: {
                    left: '5%',
                    right: '5%',
                    bottom: '10%',
                    top: '10%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 0  // 显示所有标签
                    }
                },
                yAxis: {
                    type: 'value',
                    name: '湿度 (%)',
                    nameLocation: 'end',
                    nameGap: 5,  // 减少名称与轴之间的距离
                    nameTextStyle: {
                        fontSize: 10
                    },
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 'auto',
                        formatter: '{value}'
                    }
                },
                series: [{
                    data: hums,
                    type: 'line',
                    smooth: true,
                    itemStyle: {
                        color: '#87cefa'
                    },
                    lineStyle: {
                        color: '#87cefa',
                        width: 2
                    },
                    areaStyle: {
                        color: {
                            type: 'linear',
                            x: 0,
                            y: 0,
                            x2: 0,
                            y2: 1,
                            colorStops: [{
                                offset: 0,
                                color: 'rgba(135, 206, 250, 0.3)'
                            }, {
                                offset: 1,
                                color: 'rgba(135, 206, 250, 0.05)'
                            }]
                        }
                    }
                }]
            };

            this.humidityChart.setOption(option);
        },

        handleCO2MouseEnter() {
            if (!this.isCO2ChartMode) {
                this.enlargedCardIndex = 3; // 设置CO2监控卡片为放大状态
                this.showCO2ChartOnHover = true;
                this.$nextTick(() => {
                    this.initCO2Chart();
                });
            }
        },

        handleCO2MouseLeave() {
            // 只有在非点击切换模式下才响应鼠标离开事件
            if (!this.isCO2ChartMode) {
                this.enlargedCardIndex = -1; // 重置放大状态
                this.showCO2ChartOnHover = false;
                this.$nextTick(() => {
                    this.initChart();
                });
            }
        },

        toggleCO2ChartDisplay() {
            this.isCO2ChartMode = !this.isCO2ChartMode;
            // 重置悬停状态，避免冲突
            this.showCO2ChartOnHover = false;
            this.enlargedCardIndex = -1; // 重置放大状态
            this.$nextTick(() => {
                if (this.isCO2ChartMode) {
                    this.initCO2Chart();
                } else {
                    this.initChart();
                }
            });
        },

        initCO2Chart() {
            const chartDom = document.getElementById('co2Chart');
            if (!chartDom) return;

            if (this.co2Chart) {
                this.co2Chart.dispose();
            }

            this.co2Chart = echarts.init(chartDom);

            // 准备CO2数据
            const names = this.greenhouses.map(gh => gh.id); // 使用大棚ID作为x轴
            const co2s = this.greenhouses.map(gh => {
                const co2 = gh.environment?.co2 || gh.environment?.en_co2 || 0;
                return parseFloat(co2) || 0;
            });

            const option = {
                tooltip: {
                    trigger: 'axis',
                    formatter: (params) => {
                        const dataIndex = params[0].dataIndex;
                        const greenhouse = this.greenhouses[dataIndex];
                        return `${greenhouse.name}<br/>CO₂: ${params[0].value}ppm`;
                    }
                },
                grid: {
                    left: '5%',
                    right: '5%',
                    bottom: '10%',
                    top: '10%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 0  // 显示所有标签
                    }
                },
                yAxis: {
                    type: 'value',
                    name: 'CO₂ (ppm)',
                    nameLocation: 'end',
                    nameGap: 5,  // 减少名称与轴之间的距离
                    nameTextStyle: {
                        fontSize: 10
                    },
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 'auto',
                        formatter: '{value}'
                    }
                },
                series: [{
                    data: co2s,
                    type: 'line',
                    smooth: true,
                    itemStyle: {
                        color: '#da70d6'
                    },
                    lineStyle: {
                        color: '#da70d6',
                        width: 2
                    },
                    areaStyle: {
                        color: {
                            type: 'linear',
                            x: 0,
                            y: 0,
                            x2: 0,
                            y2: 1,
                            colorStops: [{
                                offset: 0,
                                color: 'rgba(218, 112, 214, 0.3)'
                            }, {
                                offset: 1,
                                color: 'rgba(218, 112, 214, 0.05)'
                            }]
                        }
                    }
                }]
            };

            this.co2Chart.setOption(option);
        },

        handleLightMouseEnter() {
            if (!this.isLightChartMode) {
                this.enlargedCardIndex = 4; // 设置光照监控卡片为放大状态
                this.showLightChartOnHover = true;
                this.$nextTick(() => {
                    this.initLightChart();
                });
            }
        },

        handleLightMouseLeave() {
            // 只有在非点击切换模式下才响应鼠标离开事件
            if (!this.isLightChartMode) {
                this.enlargedCardIndex = -1; // 重置放大状态
                this.showLightChartOnHover = false;
                this.$nextTick(() => {
                    this.initChart();
                });
            }
        },

        toggleLightChartDisplay() {
            this.isLightChartMode = !this.isLightChartMode;
            // 重置悬停状态，避免冲突
            this.showLightChartOnHover = false;
            this.enlargedCardIndex = -1; // 重置放大状态
            this.$nextTick(() => {
                if (this.isLightChartMode) {
                    this.initLightChart();
                } else {
                    this.initChart();
                }
            });
        },

        handleEnvironmentMouseEnter() {
            this.enlargedCardIndex = 5; // 设置环境参数趋势卡片为放大状态
        },

        handleEnvironmentMouseLeave() {
            this.enlargedCardIndex = -1; // 重置放大状态
        },

        initLightChart() {
            const chartDom = document.getElementById('lightChart');
            if (!chartDom) return;

            if (this.lightChart) {
                this.lightChart.dispose();
            }

            this.lightChart = echarts.init(chartDom);

            // 准备光照数据
            const names = this.greenhouses.map(gh => gh.id); // 使用大棚ID作为x轴
            const lights = this.greenhouses.map(gh => {
                const light = gh.environment?.light || gh.environment?.en_light || 0;
                return parseFloat(light) || 0;
            });

            const option = {
                tooltip: {
                    trigger: 'axis',
                    formatter: (params) => {
                        const dataIndex = params[0].dataIndex;
                        const greenhouse = this.greenhouses[dataIndex];
                        return `${greenhouse.name}<br/>光照: ${params[0].value}lux`;
                    }
                },
                grid: {
                    left: '5%',
                    right: '5%',
                    bottom: '10%',
                    top: '10%',
                    containLabel: true
                },
                xAxis: {
                    type: 'category',
                    data: names,
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 0  // 显示所有标签
                    }
                },
                yAxis: {
                    type: 'value',
                    name: '光照 (lux)',
                    nameLocation: 'end',
                    nameGap: 5,  // 减少名称与轴之间的距离
                    nameTextStyle: {
                        fontSize: 10
                    },
                    axisLabel: {
                        color: '#fff',
                        fontSize: 10,
                        interval: 'auto',
                        formatter: '{value}'
                    }
                },
                series: [{
                    data: lights,
                    type: 'line',
                    smooth: true,
                    itemStyle: {
                        color: '#ffd700'
                    },
                    lineStyle: {
                        color: '#ffd700',
                        width: 2
                    },
                    areaStyle: {
                        color: {
                            type: 'linear',
                            x: 0,
                            y: 0,
                            x2: 0,
                            y2: 1,
                            colorStops: [{
                                offset: 0,
                                color: 'rgba(255, 215, 0, 0.3)'
                            }, {
                                offset: 1,
                                color: 'rgba(255, 215, 0, 0.05)'
                            }]
                        }
                    }
                }]
            };

            this.lightChart.setOption(option);
        },

        toggleChartDisplay() {
            this.isPieChartMode = !this.isPieChartMode;
            // 重置悬停状态，避免冲突
            this.showPieOnHover = false;
            this.enlargedCardIndex = -1; // 重置放大状态
            this.$nextTick(() => {
                if (this.isPieChartMode) {
                    this.initGreenhouseStatusChart();
                } else {
                    this.initChart();
                }
            });
        }
    },
    beforeDestroy() {
        if (this.chart) {
            this.chart.dispose();
        }
        if (this.greenhouseStatusChart) {
            this.greenhouseStatusChart.dispose();
        }
        if (this.tempChart) {
            this.tempChart.dispose();
        }
        if (this.humidityChart) {
            this.humidityChart.dispose();
        }
        if (this.co2Chart) {
            this.co2Chart.dispose();
        }
        if (this.lightChart) {
            this.lightChart.dispose();
        }
    }
});
