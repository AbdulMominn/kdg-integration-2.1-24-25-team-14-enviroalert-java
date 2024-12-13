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


    function SendDataToController(ul_element){
        ul_element.preventDefault();
        const macAddress = ul_element.getAttribute('data-mac-address');

        if (macAddress){
            window.location.href = "/GasLeakReport/${macAddress}"
        }
    }
