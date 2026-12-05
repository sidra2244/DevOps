const express = require('express');
const { MongoClient } = require('mongodb');

const app = express();
const url = 'mongodb://mongo:27017';
const client = new MongoClient(url);

app.get('/', async (req, res) => {
    try {
        await client.connect();

        const db = client.db('mydatabase');
        const collection = db.collection('visitors');

        await collection.insertOne({
            message: 'Hello from Node.js and MongoDB!'
        });

        const count = await collection.countDocuments();

        res.send(`
            <h1>Node.js + MongoDB Application</h1>
            <p>Hello from Node.js and MongoDB!</p>
            <p>Total visits: ${count}</p>
        `);
    } catch (error) {
        res.status(500).send(error.message);
    }
});

app.listen(3000, '0.0.0.0', () => {
    console.log('Server running on port 3000');
});
