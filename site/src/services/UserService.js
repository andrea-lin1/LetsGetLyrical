const API_BASE_URL = "/api/user";

const UserService = {
    async makeRequest(endpoint, data) {
        const response = await fetch(`${API_BASE_URL}/${endpoint}`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(data),
        });
        
        const responseData = await response.json();
        
        if (!response.ok) {
            const errorMessage = responseData.error ||
                responseData.message ||
                JSON.stringify(responseData);
            throw new Error(errorMessage);
        }
        
        return responseData;
    },
    
    async signup(data) {
        return this.makeRequest("signup", data);
    },
    
    async login(data) {
        return this.makeRequest("login", data);
    }
};

export default UserService;