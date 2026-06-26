import sqlite3
from flask import Flask

app = Flask(__name__)

@app.route('/users')
def users():
    return "<p>Localhost works!<p>"

if __name__ == '__main__':
    connection = sqlite3.connect('users.db')
    cursor = connection.cursor()
    cursor.execute('CREATE TABLE IF NOT EXISTS users(email, first_name, last_name, age, birth_date, profile_image)')
    connection.close()

else:
    app.run()
