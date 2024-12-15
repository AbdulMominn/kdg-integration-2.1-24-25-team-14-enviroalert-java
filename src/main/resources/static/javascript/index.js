    window.onscroll = function() {
        var navBar = document.querySelector('.navbar');
        if (window.scrollY > 500) {
            navBar.classList.add('scrolled');
        } else {
            navBar.classList.remove('scrolled');
        }
}

    google.charts.load('current', {'packages':['corechart']});
    google.charts.setOnLoadCallback(drawChart);


    async function drawChart() {
            const response = await fetch('/sensor_data.json');
            const sensorData = await response.json();

            const data = [['Timestamp', 'CO Level', 'Smoke Level', 'LPG Level']];
            sensorData.forEach(sensor => {
                data.push([
                    new Date(sensor.timestamp),
                    sensor.coLevel,
                    sensor.smokeLevel,
                    sensor.lpgLevel
                ]);
            });


            const dataTable = google.visualization.arrayToDataTable(data);
            const options = {
                title: 'Sensor Readings Line Graph',
                curveType: 'function',
                legend: { position: 'bottom' },
                hAxis: { title: 'Time',
                    titleTextStyle: {color: '#023b53'},
                    textStyle:{color: '#160445'}

                },
                vAxis: { title: 'Sensor Levels',
                    titleTextStyle: {color: '#023b53'},
                    textStyle:{color: '#160445'}
                },
                colors: ['#FF5733', '#060e08', '#3357FF']
            };

            const chart = new google.visualization.LineChart(document.getElementById('chart_div'));
            chart.draw(dataTable, options);

    }

    // Chart.js for graphs
    async function loadChartData() {
        const response = await fetch('/sensor_data.json');
        const chartData = await response.json();

        // Function to create a bar chart
        function createBarChart(ctx, labels, data, title, color) {
            return new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: labels,
                    datasets: [{
                        label: title,
                        data: data,
                        backgroundColor: color.map(c => `${c}33`),
                        borderColor: color,
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    scales: {
                        y: { beginAtZero: true }
                    }
                }
            });
        }

        // Function to create a line chart
        function createLineChart(ctx, labels, datasets, title) {
            return new Chart(ctx, {
                type: 'line',
                data: { labels: labels, datasets: datasets },
                options: {
                    responsive: true,
                    plugins: { title: { display: true, text: title } },
                    scales: {
                        x: { title: { display: true, text: 'Time' } },
                        y: { title: { display: true, text: 'Levels' } }
                    }
                }
            });
        }

        // Function to create an area chart (Line chart with fill)
        function createAreaChart(ctx, labels, datasets, title) {
            datasets.forEach(dataset => {
                dataset.fill = true;
                dataset.tension = 0.4;
            });
            return new Chart(ctx, {
                type: 'line',
                data: { labels: labels, datasets: datasets },
                options: {
                    responsive: true,
                    plugins: { title: { display: true, text: title } },
                    scales: {
                        x: { title: { display: true, text: 'Time' } },
                        y: { title: { display: true, text: 'Levels' } }
                    }
                }
            });
        }

        // Function to create a doughnut chart
        function createDoughnutChart(ctx, labels, data, colors, title) {
            return new Chart(ctx, {
                type: 'doughnut',
                data: {
                    labels: labels,
                    datasets: [{
                        label: title,
                        data: data,
                        backgroundColor: colors.map(c => `${c}CC`),
                        borderColor: colors,
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { title: { display: true, text: title } }
                }
            });
        }

        // Graph 1: Today's event levels for CO, Smoke, LPG (Area Chart)
        createAreaChart(
            document.getElementById('todayEventChart').getContext('2d'),
            ['CO Level', 'Smoke Level', 'LPG Level'],
            [{
                label: 'Today\'s Levels',
                data: [chartData.today.co, chartData.today.smoke, chartData.today.lpg],
                borderColor: '#FF5733',
                backgroundColor: '#FF573333'
            }],
            'Today\'s Levels'
        );

        // Graph 2: LPG levels for current and previous week (Line Chart)
        createLineChart(
            document.getElementById('lpgWeeklyChart').getContext('2d'),
            chartData.weekly.labels,
            [
                {
                    label: 'Current Week',
                    data: chartData.weekly.lpg.current,
                    borderColor: '#FF5733',
                    backgroundColor: '#FF573333',
                    fill: false
                },
                {
                    label: 'Previous Week',
                    data: chartData.weekly.lpg.previous,
                    borderColor: '#3357FF',
                    backgroundColor: '#3357FF33',
                    fill: false
                }
            ],
            'LPG Levels (Weekly Comparison)'
        );

        // Graph 3: CO levels for current and previous week (Bar Chart)
        createBarChart(
            document.getElementById('coWeeklyChart').getContext('2d'),
            chartData.weekly.labels,
            chartData.weekly.co.current,
            'CO Levels (Current Week)',
            ['#FF5733']
        );

        // Graph 4: Smoke levels for current and previous week (Doughnut Chart)
        createDoughnutChart(
            document.getElementById('smokeWeeklyChart').getContext('2d'),
            chartData.weekly.labels,
            chartData.weekly.smoke.current,
            ['#FF5733', '#3357FF', '#FFCE56', '#4BC0C0', '#9966FF', '#FF9F40', '#060e08'],
            'Smoke Levels (Current Week)'
        );

        // Graph 5: Daily, weekly, and monthly averages for CO (Area Chart)
        createAreaChart(
            document.getElementById('coAveragesChart').getContext('2d'),
            ['Daily', 'Weekly', 'Monthly'],
            [{
                label: 'CO Averages',
                data: [chartData.averages.co.daily, chartData.averages.co.weekly, chartData.averages.co.monthly],
                borderColor: '#FF5733',
                backgroundColor: '#FF573333'
            }],
            'CO Averages'
        );

        // Graph 6: Daily, weekly, and monthly averages for Smoke (Area Chart)
        createAreaChart(
            document.getElementById('smokeAveragesChart').getContext('2d'),
            ['Daily Avg', 'Weekly Avg', 'Monthly Avg'],
            [{
                label: 'Smoke Averages',
                data: [chartData.averages.smoke.daily, chartData.averages.smoke.weekly, chartData.averages.smoke.monthly],
                borderColor: '#3357FF',
                backgroundColor: '#3357FF33'
            }],
            'Smoke Averages'
        );

        // Graph 7: Daily, weekly, and monthly averages for LPG (Doughnut Chart)
        createDoughnutChart(
            document.getElementById('lpgAveragesChart').getContext('2d'),
            ['Daily Avg', 'Weekly Avg', 'Monthly Avg'],
            [chartData.averages.lpg.daily, chartData.averages.lpg.weekly, chartData.averages.lpg.monthly],
            ['#FF5733', '#3357FF', '#9966FF'],
            'LPG Averages'
        );
    }
    async function loadChartData() {
        const response = await fetch('/sensor_data.json');
        const chartData = await response.json();

        createAreaChart(
            document.getElementById('todayEventChart').getContext('2d'),
            ['CO Level', 'Smoke Level', 'LPG Level'],
            [{
                label: 'Today\'s Levels',
                data: [chartData.today.co, chartData.today.smoke, chartData.today.lpg],
                borderColor: '#FF5733',
                backgroundColor: '#FF573333'
            }],
            'Today\'s Levels'
        );
    }

    function CreatGaugeCharts(){

    }
    // Load the chart data
    loadChartData();

