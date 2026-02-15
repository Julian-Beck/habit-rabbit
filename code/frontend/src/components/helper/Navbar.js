import React, { useEffect, useState } from 'react';
import '../../styles/login.css';
import '../../styles/index.css'
import HabitList from '../habits/HabitList';
import ProfileUI from '../profile/Profile';
/**
 * A navigation component that acts as a tab-based switcher for the main content areas.
 * * This component manages the visibility of the `ProfileUI` and `HabitList` components.
 * It tracks the active view via state and ensures that the user data is synchronized
 * when passed down from the parent component.
 * * @component
 * @param {Object} props - Component properties.
 * @param {Object} props.user - The current user object containing profile details and habits.
 * @param onDataChanged - The function to reload if habits were checked / unchecked.
 * @returns {JSX.Element} The rendered Navbar with tab buttons and the active content view.
 */
function Navbar({ user: propUser , onDataChanged: onDataChanged }) {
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
                    <HabitList habits={user?.habits || []} onHabitChecked={onDataChanged} />
                )}
            </div>
        </div>
    );
};

export default Navbar;