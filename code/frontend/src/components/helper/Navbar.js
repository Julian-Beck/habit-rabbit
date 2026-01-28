import React, { useEffect, useState } from 'react';
import '../../styles/login.css';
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
            <div>
                <button onClick={() => {setActiveComponent(ProfileUI.name)}} >
                    {ProfileUI.name}
                </button>
                <button onClick={() => {setActiveComponent(HabitList.name)}} >
                    {HabitList.name}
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