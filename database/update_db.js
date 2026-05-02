const fs = require('fs');
const mysql = require('mysql');

const intro = fs.readFileSync('d:/aicourse1/database/intro.txt', 'utf8');
const evaluation = fs.readFileSync('d:/aicourse1/database/evaluation.txt', 'utf8');

const connection = mysql.createConnection({
  host: 'localhost',
  user: 'root',
  password: '123456',
  database: 'ai_course_system',
  charset: 'utf8mb4'
});

connection.connect();

connection.query(
  'UPDATE kg_knowledge_point SET introduction = ? WHERE id = 7',
  [intro],
  (err, result) => {
    if (err) {
      console.error('Error updating introduction:', err);
    } else {
      console.log('Introduction updated successfully');
    }
  }
);

connection.query(
  'UPDATE kg_knowledge_point SET evaluation = ? WHERE id = 7',
  [evaluation],
  (err, result) => {
    if (err) {
      console.error('Error updating evaluation:', err);
    } else {
      console.log('Evaluation updated successfully');
    }
    connection.end();
  }
);
