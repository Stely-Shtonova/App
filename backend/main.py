import sqlite3
import argparse
from flask import Flask, request, jsonify
import re

parser = argparse.ArgumentParser()
parser.add_argument("--init", action="store_true")
args = parser.parse_args()

app = Flask(__name__)


@app.route('/users', methods=['GET'])
def get_users():
    con = sqlite3.connect('users.db')
    cursor = con.cursor()
    users = cursor.execute('SELECT first_name, last_name FROM users').fetchall()
    con.close()
    return jsonify(users)


@app.route('/users/create', methods=['POST'])
def create_user():
    data = request.get_json()
    if not data:
        return jsonify({"success": False, "message": "No data provided"})

    email = data.get('email')
    email_regex = r"^[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+$"
    if not re.match(email_regex, email):
        return jsonify({"success": False, "message": "Invalid email"})

    first_name = data.get('first_name')
    last_name = data.get('last_name')
    age = data.get('age')
    birth_date = data.get('birth_date')
    profile_image = data.get('profile_image', '')
    if not email or not first_name or not last_name or not birth_date:
        return jsonify({"success": False, "message": "Missing required data fields"})

    con = sqlite3.connect('users.db')
    cursor = con.cursor()
    existing_email = cursor.execute('SELECT * FROM users WHERE email = ?', (email,)).fetchone()
    if existing_email:
        con.commit()
        con.close()
        return jsonify({'success': False, 'message': 'User with this email already exists!'})

    cursor.execute('INSERT INTO users VALUES(?, ?, ?, ?, ?, ?)',
                   (email, first_name, last_name, age, birth_date, profile_image))
    con.commit()
    con.close()
    return jsonify({'success': True, "message": "User created successfully!"})

@app.route('/users/<email>', methods = ['GET'])
def user_info(email):
    con = sqlite3.connect('users.db')
    cursor = con.cursor()
    existing_email = cursor.execute('SELECT email FROM users WHERE email = ?', (email, )).fetchone()
    if existing_email:
        info = cursor.execute('SELECT first_name, last_name, age, birth_date, profile_image FROM users WHERE email = ?', (email, )).fetchone()
        con.close()
        return jsonify(info)
    con.close()
    return jsonify({'success': False, 'message': 'User with this email does not exist!'})

@app.route('/users/<email>', methods=['DELETE'])
def delete_email(email):
    con = sqlite3.connect('users.db')
    cursor = con.cursor()
    existing_email = cursor.execute('SELECT * FROM users WHERE email = ?', (email, )).fetchone()
    if existing_email:
        cursor.execute('DELETE FROM users WHERE email = ?', (email,))
        con.commit()
        con.close()
        return jsonify({'success': True, 'message': f'User with email {email} was deleted!'})
    con.commit()
    con.close()
    return jsonify({'success': False, 'message': "User with this email doesn't exist!"})


if args.init:
    connection = sqlite3.connect('users.db')
    cursor = connection.cursor()
    cursor.execute('CREATE TABLE IF NOT EXISTS users(email, first_name, last_name, age, birth_date, profile_image)')
    connection.close()
else:
    app.run()
