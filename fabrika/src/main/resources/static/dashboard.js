const todayText = document.getElementById("todayText");

if (todayText) {
    const now = new Date();
    todayText.textContent = now.toLocaleString("tr-TR", {
        day: "2-digit",
        month: "long",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
    });
}

const canvas = document.getElementById("stockChart");
if (canvas instanceof HTMLCanvasElement) {
    const ctx = canvas.getContext("2d");
    if (ctx) {
        const width = canvas.width;
        const height = canvas.height;
        const padding = 28;
        const valuesIn = [30, 45, 40, 70, 60, 55, 68, 52, 74, 62, 80, 58, 42, 66, 51];
        const valuesOut = [15, 26, 48, 33, 40, 71, 50, 22, 44, 77, 64, 59, 73, 49, 78];

        const maxValue = 100;
        const xStep = (width - padding * 2) / (valuesIn.length - 1);

        const toPoint = (arr, i) => {
            const x = padding + i * xStep;
            const y = height - padding - (arr[i] / maxValue) * (height - padding * 2);
            return { x, y };
        };

        const drawLine = (arr, color) => {
            ctx.beginPath();
            arr.forEach((_, i) => {
                const p = toPoint(arr, i);
                if (i === 0) {
                    ctx.moveTo(p.x, p.y);
                } else {
                    ctx.lineTo(p.x, p.y);
                }
            });
            ctx.strokeStyle = color;
            ctx.lineWidth = 3;
            ctx.stroke();
        };

        drawLine(valuesIn, "#61b4ff");
        drawLine(valuesOut, "#f4a648");
    }
}
