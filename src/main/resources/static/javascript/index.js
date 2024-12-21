// Global variable at the top of the file
let stompClient = null;

window.onscroll = function() {
    const navBar = document.querySelector('.navbar');
    if (window.scrollY > 500) {
        navBar.classList.add('scrolled');
    } else {
        navBar.classList.remove('scrolled');
    }
};

// Replace your existing initializeWebSocket function with this one
function initializeWebSocket() {
    const socket = new SockJS('http://localhost:8080/ws-endpoint');
    stompClient = Stomp.over(socket);

    stompClient.connect({},
        function (frame) {
            console.log('Connected: ' + frame);
            stompClient.subscribe('/user/queue/alerts', function (message) {
                console.log("Message received:", message.body);
                try {
                    const alertNotification = JSON.parse(message.body);
                    showPopup(alertNotification);
                } catch (error) {
                    console.error('Error processing alert:', error);
                }
            });
        },
        function (error) {
            console.error('WebSocket connection error:', error);
            setTimeout(initializeWebSocket, 5000);
        }
    );
}

// Replace your existing DOMContentLoaded event listener with this one
document.addEventListener("DOMContentLoaded", () => {
    const fetchAlerts = async () => {
        try {
            const response = await fetch("/api/alerts", {
                credentials: 'include'
            });
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            const alerts = await response.json();
            alerts.forEach(alert => showPopup(alert));
        } catch (error) {
            console.error("Error fetching alerts:", error);
        }
    };

    fetchAlerts();
    initializeWebSocket();
});

// Your existing showPopup function remains the same
function showPopup(alert) {
    const modalHtml = `
        <div class="modal fade" id="alertModal${alert.id}" tabindex="-1" aria-labelledby="alertModalLabel${alert.id}" aria-hidden="true">
            <div class="modal-dialog">
                <div class="modal-content">
                    <div class="modal-header bg-danger text-white">
                        <h5 class="modal-title" id="alertModalLabel${alert.id}">Alert: ${alert.sensorName}</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body">
                        <p>${alert.message}</p>
                        <p><strong>Time:</strong> ${new Date(alert.timestamp).toLocaleString()}</p>
                        <p><strong>Sensor Location:</strong> ${alert.location}</p>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                    </div>
                </div>
            </div>
        </div>
    `;
    document.body.insertAdjacentHTML("beforeend", modalHtml);
    const modal = new bootstrap.Modal(document.getElementById(`alertModal${alert.id}`));
    modal.show();
}