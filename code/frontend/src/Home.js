import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';

const Home = () => {
    const navigate = useNavigate();

    useEffect(() => {
        const checkCookies = async () => {
            try {
                const response = await fetch('http://localhost:8080/api/user/', {
                    method: 'GET',
                    credentials: 'include', // Include cookies in the request
                });

                if (!response.ok) {
                    // If the response is not ok, redirect to login
                    navigate('/login');
                }
                // If validated, do nothing and show the empty page
            } catch (error) {
                console.error('Error checking cookies:', error);
                navigate('/'); // Redirect on error
            }
        };

        checkCookies();
    }, [navigate]);

    return <div className="home-page"> {/* Empty page content here */} </div>;
};

export default Home;