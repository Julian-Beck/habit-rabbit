import React, { useEffect, useState } from 'react';
import '../../styles/login.css';
import '../../styles/index.css'
import HabitList from '../habits/HabitList';
import ProfileUI from '../profile/Profile';

function Navbar({ user: propUser }) {
    const [activeComponent, setActiveComponent] = useState(HabitList.name);
    const [user, setUser] = useState(propUser);

    useEffect(() => {
        setUser(propUser);
    }, [propUser]);

    return (
        <div>
            <div className="navbar-tabs-container">
                <button className={`tabs-button ${activeComponent === 'ProfileUI' ? 'active' : ''}`} onClick={() => {setActiveComponent(ProfileUI.name)}} >
                    Profile
                </button>
                <button className={`tabs-button ${activeComponent === 'HabitList' ? 'active' : ''}`} onClick={() => {setActiveComponent(HabitList.name)}} >
                    Habits
                </button>
            </div>
            <div>
                { activeComponent === ProfileUI.name && (
                    <ProfileUI user={user}/>
                )}

                { activeComponent === HabitList.name && (
                    <HabitList habits={user?.habits || []} />
                )}
            </div>
        </div>
    );
};

export default Navbar;