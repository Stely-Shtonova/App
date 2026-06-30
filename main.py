import sqlite3
import argparse
from flask import Flask


parser = argparse.ArgumentParser()
parser.add_argument("--init", action="store_true")
args = parser.parse_args()

app = Flask(__name__)

@app.route('/users')
def users():
    return "<p>Localhost works!</p>"

if args.init:
    connection = sqlite3.connect('users.db')
    cursor = connection.cursor()
    cursor.execute('CREATE TABLE IF NOT EXISTS users(email, first_name, last_name, age, birth_date, profile_image)')
    connection.close()
else:
    app.run()
