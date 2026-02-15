import React, { useEffect, useState } from 'react';
import '../../styles/login.css';
import '../../styles/index.css'
import HabitList from '../habits/HabitList';
import ProfileUI from '../profile/Profile';

/**
 * Tab-based navigation component that switches between the Profile and Habits views.
 *
 * <p>
 * The component manages the currently active view using internal state.
 * It renders either {@link ProfileUI} or {@link HabitList} depending on
 * the selected tab.
 * </p>
 *
 * <p>
 * The incoming {@code user} prop is synchronized into local state to ensure
 * re-rendering when the parent updates the user object (e.g., after profile changes).
 * </p>
 *
 * @component
 *
 * @param {Object} props
 * Component props.
 *
 * @param {Object} props.user
 * The currently authenticated user object.
 *
 * @param {number|string} props.user.id
 * Unique identifier of the user.
 *
 * @param {string} props.user.name
 * Username of the user.
 *
 * @param {Array<Object>} props.user.habits
 * List of habit entities belonging to the user.
 *
 * @returns {JSX.Element}
 * A navigation container with tab buttons and the currently active content view.
 */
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
}

export default Navbar;