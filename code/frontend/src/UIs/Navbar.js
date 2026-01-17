import React, { useState } from 'react';
import '../styles/login.css';

function Navbar({components}) {
    const [activeComponent, setActiveComponent] = useState(0);
    
    return (
        <div>
            <div>
                {components.map((Component, index) => (
                    <button key={index} onClick={() => {setActiveComponent(index)}} className="component-wrapper">
                        {Component.name}
                    </button>
                ))}
            </div>
            <div>
                {components.map((Component, index) => (
                    <div 
                        key={index} 
                        className="component-wrapper"
                        style={{ display: activeComponent === index ? 'block' : 'none' }} >
                        {activeComponent === index && <Component />}
                    </div>
                ))}
            </div>
        </div>
    );
};

export default Navbar;