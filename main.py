import sqlite3
import argparse
from flask import Flask, request, jsonify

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
    email = data.get('email')
    con = sqlite3.connect('users.db')
    cursor = con.cursor()
    existing_email = cursor.execute('SELECT * FROM users WHERE email = ?', (email,)).fetchone()
    if existing_email:
        con.commit()
        con.close()
        return jsonify({'success': False, 'message': 'User with this email already exists!'})
    cursor.execute('INSERT INTO users VALUES(?, ?, ?, ?, ?, ?)',
                   (email, data['fname'], data['lname'], data['age'], data['bdate'], data['profileImage']))
    con.commit()
    con.close()
    return jsonify({'success': True})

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
