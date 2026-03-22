// Firebase configuration
// Replace these values with your real Firebase project credentials
import { initializeApp } from 'firebase/app'
import { getAuth } from 'firebase/auth'
import { getStorage } from 'firebase/storage'

const firebaseConfig = {
  apiKey:            "AIzaSyBX5dh6pQDKMPgQsun9XBM1L57ySPmyqPc",
  authDomain:        "brewgo-c501b.firebaseapp.com",
  projectId:         "brewgo-c501b",
  storageBucket:     "brewgo-c501b.firebasestorage.app",
  messagingSenderId: "439499082749",
  appId:             "1:439499082749:web:a6912517c1f3cccbabe794",
  measurementId:     "G-6X1YZWCLME"
}

const app  = initializeApp(firebaseConfig)
export const auth    = getAuth(app)
export const storage = getStorage(app)
