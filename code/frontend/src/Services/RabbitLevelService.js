const getTotalDoneCount = async () => {
    const res = await fetch("http://localhost:8080/api/tracker/done/count", {
        method: "GET",
        credentials: "include",
    });

    const text = await res.text();
    if (!res.ok) throw new Error(text || res.statusText);

    return Number(text);
};

export default getTotalDoneCount;