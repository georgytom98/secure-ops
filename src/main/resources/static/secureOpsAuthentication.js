(async () => {
    try {
        let auth_result = null;
        
        const email = prompt("Enter your registered email: ");
        if (!email) throw new Error("Invalid Email");
        
        const password = prompt("Enter your password: ");
        if (!password) throw new Error("Invalid Password");

        console.log("Authenticating user...");
        const authResponse = await fetch("/api/auth/login", {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({email: email, password: password})
        });

        if (!authResponse.ok)
            throw new Error(`Authentication HTTP Error. Status: ${authResponse.status}`);
        
        const { accessToken: jwt } = await authResponse.json();
        if (!jwt) throw new Error("Authentication Failed, invalid access token");
        console.log("Access Token retrived successfully");

        console.log("Fetching Websocket OTT...")
        const ottResponse = await fetch("/api/websocket/ticket", {
            method: 'POST',
            headers: {Authorization: `Bearer ${jwt}`}
        });

        if (!ottResponse.ok) throw new Error(`OTT retrival failed. Status: ${ottResponse.status}`)
        console.log("Ticket Status: ", ottResponse.status);
        
        const { ticket: ott } = await ottResponse.json();
        if (!ott) throw new Error("Invalid WS OTT");
        console.log("OTT status: Success");
        
        const protocol = location.protocol === "https:" ? "wss" : "ws";
        const wsUrl = `${protocol}://${location.host}/ws/order-notifications` +
            `?ticket=${encodeURIComponent(ott)}`;

        console.log(`Connecting to WebSocket: ${wsUrl}`);
        const socket = new WebSocket(wsUrl);
        
        socket.onopen = () => {
            console.log("%c Authenticated Websocket Connected:", "color: green; font-weight: bold");
        };
        
        socket.onmessage = (event) => {
            console.log("New Notification received:", event.data);
        };

        socket.onerror = (error) => {
            console.log("Websocket Connection Error", error);
        }
        
        socket.onclose = (event) => {
            console.error(`Websocket Connection Closed. Code: ${event.code}, Reason: ${event.reason || 'None'}`);
        };
        
    } catch (error) {
        console.error("%c Snippet Error ", "color: red; font-weight: bold;", error.message);
    }
}
)();