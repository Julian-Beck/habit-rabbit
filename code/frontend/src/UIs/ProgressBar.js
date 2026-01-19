import {use, useMemo, useState} from "react";
import getTotalDoneCount from "../Services/RabbitLevelService";
import React from "react";

function ProgressBar() {
    const totalDoneCount = useMemo(() => getTotalDoneCount(), [getTotalDoneCount]);

    return (
        <div>
            <progress value={totalDoneCount} max={10}/>
        </div>
    );
}

export default ProgressBar;