const express = require('express');
const path = require('path');
const app = express();
const PORT = process.env.PORT || 3000;

// Serve static files from the root directory
app.use(express.static(__dirname));

// For any other request, serve index.html (useful for SPA-like behavior)
app.get('*', (req, res) => {
    // If the request is for a file that doesn't exist, we fallback to index.html
    // but first we check if it's a static file request
    if (req.path.includes('.')) {
        res.status(404).send('File not found');
    } else {
        res.sendFile(path.join(__dirname, 'index.html'));
    }
});

const startServer = (port) => {
    const server = app.listen(port, () => {
        console.log(`
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║                🎓 BrightBud Frontend Started 🎓           ║
║                                                           ║
║  URL: http://localhost:${port}                               ║
║  Port: ${port}                                               ║
║                                                           ║
║  Connects to Backend: http://localhost:8080               ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
    `);
    }).on('error', (err) => {
        if (err.code === 'EADDRINUSE') {
            console.log(`Port ${port} is busy, trying ${port + 1}...`);
            startServer(port + 1);
        } else {
            console.error(err);
        }
    });
};

startServer(PORT);
