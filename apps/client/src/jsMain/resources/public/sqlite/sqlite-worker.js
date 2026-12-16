/*
 * Based on the androidx WebWorkerSQLiteDriver reference worker:
 * https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:sqlite/sqlite-web-worker-test/web-worker/worker.js
 *
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import sqlite3InitModule from './sqlite3.js';

const KEY_DATABASE_NAME = 'bookkme-keys';
const KEY_DATABASE_VERSION = 1;
const KEY_STORE_NAME = 'keys';
const DATABASE_KEY_NAME = 'database';
const DATABASE_KEY_BYTES = 32;
const WRAPPING_NONCE_BYTES = 12;
const ENCRYPTED_VFS_PREFIX = 'multipleciphers-';
const OPFS_VFS_NAME = 'opfs';
const SAH_POOL_VFS_NAME = 'bookkme-sahpool';
const BUSY_TIMEOUT_MILLIS = 10000;
const DATABASE_FILE_SUFFIXES = ['', '-journal', '-wal'];

let sqlite3 = null;
let storage = null;

const databases = new Map();
const announcedTotalChanges = new Map();
const databaseChanges = new BroadcastChannel('bookkme-db-changes');
const statements = new Map();

let nextDatabaseId = 0;
let nextStatementId = 0;

async function createStorage(instance) {
    let key;
    try {
        key = await loadDatabaseKey();
    } catch (error) {
        console.warn('SQLite encryption key is unavailable, using an in-memory database.', error);
        return memoryStorage(instance);
    }
    if (instance.oo1.OpfsDb) {
        console.info('SQLite storage: encrypted OPFS, shared between tabs.');
        return {
            open: (fileName) => openEncrypted(instance, fileName, OPFS_VFS_NAME, key),
            remove: (fileName) => removeFiles(fileName, removeOpfsFile),
        };
    }
    try {
        const pool = await instance.installOpfsSAHPoolVfs({name: SAH_POOL_VFS_NAME});
        console.info('SQLite storage: encrypted OPFS SAH pool, this tab only (page is not cross-origin isolated).');
        return {
            open: (fileName) => openEncrypted(instance, '/' + fileName, SAH_POOL_VFS_NAME, key),
            remove: (fileName) => removeFiles('/' + fileName, (name) => pool.unlink(name)),
        };
    } catch (error) {
        console.warn('SQLite OPFS storage is unavailable, using an in-memory database.', error);
        return memoryStorage(instance);
    }
}

async function loadDatabaseKey() {
    const generated = await generateWrappedDatabaseKey();
    const keyDatabase = await openKeyDatabase();
    try {
        const record = await storedOrSaved(keyDatabase, generated);
        const databaseKey = await crypto.subtle.decrypt(
            {name: 'AES-GCM', iv: record.iv},
            record.wrappingKey,
            record.wrappedKey
        );
        return toHex(new Uint8Array(databaseKey));
    } finally {
        keyDatabase.close();
    }
}

async function generateWrappedDatabaseKey() {
    const wrappingKey = await crypto.subtle.generateKey({name: 'AES-GCM', length: 256}, false, ['encrypt', 'decrypt']);
    const iv = crypto.getRandomValues(new Uint8Array(WRAPPING_NONCE_BYTES));
    const databaseKey = crypto.getRandomValues(new Uint8Array(DATABASE_KEY_BYTES));
    const wrappedKey = await crypto.subtle.encrypt({name: 'AES-GCM', iv}, wrappingKey, databaseKey);
    return {wrappingKey, iv, wrappedKey};
}

function openKeyDatabase() {
    return new Promise((resolve, reject) => {
        const request = indexedDB.open(KEY_DATABASE_NAME, KEY_DATABASE_VERSION);
        request.onupgradeneeded = () => request.result.createObjectStore(KEY_STORE_NAME);
        request.onsuccess = () => resolve(request.result);
        request.onerror = () => reject(request.error);
    });
}

function storedOrSaved(keyDatabase, generated) {
    return new Promise((resolve, reject) => {
        const transaction = keyDatabase.transaction(KEY_STORE_NAME, 'readwrite');
        const store = transaction.objectStore(KEY_STORE_NAME);
        let record = generated;
        const read = store.get(DATABASE_KEY_NAME);
        read.onsuccess = () => {
            if (read.result) {
                record = read.result;
            } else {
                store.put(generated, DATABASE_KEY_NAME);
            }
        };
        transaction.oncomplete = () => resolve(record);
        transaction.onabort = () => reject(transaction.error);
    });
}

function toHex(bytes) {
    return Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('');
}

function openEncrypted(instance, fileName, vfsName, key) {
    const database = new instance.oo1.DB({filename: fileName, vfs: ENCRYPTED_VFS_PREFIX + vfsName, flags: 'c'});
    try {
        database.exec(`PRAGMA key = 'raw:hex:${key}'`);
        database.exec(`PRAGMA busy_timeout = ${BUSY_TIMEOUT_MILLIS}`);
        database.exec('SELECT count(*) FROM sqlite_master');
        return database;
    } catch (error) {
        database.close();
        throw error;
    }
}

async function removeFiles(fileName, unlink) {
    for (const suffix of DATABASE_FILE_SUFFIXES) {
        await unlink(fileName + suffix);
    }
}

async function removeOpfsFile(name) {
    const root = await navigator.storage.getDirectory();
    try {
        await root.removeEntry(name);
    } catch (error) {
        if (error.name !== 'NotFoundError') throw error;
    }
}

function memoryStorage(instance) {
    return {
        open: () => new instance.oo1.DB(':memory:'),
        remove: async () => {},
    };
}

async function openDatabase(fileName) {
    try {
        return storage.open(fileName);
    } catch (error) {
        if (!isUnreadable(error)) throw error;
        console.warn('SQLite database is not readable with the current key, starting an empty one.');
        await storage.remove(fileName);
        return storage.open(fileName);
    }
}

function isUnreadable(error) {
    return (error.resultCode & 0xff) === sqlite3.capi.SQLITE_NOTADB;
}

async function openRequest(id, requestData) {
    try {
        const database = await openDatabase(requestData.fileName);
        const newDatabaseId = nextDatabaseId++;
        databases.set(newDatabaseId, database);
        postMessage({'id': id, data: {'databaseId': newDatabaseId}});
    } catch (error) {
        postMessage({'id': id, error: error.message});
    }
}

function prepareRequest(id, requestData) {
    try {
        const newStatementId = nextStatementId++;
        const resultData = {
            'statementId': newStatementId,
            'parameterCount': 0,
            'columnNames': []
        };
        const database = databases.get(requestData.databaseId);
        if (!database) {
            postMessage({'id': id, error: "Invalid database ID: " + requestData.databaseId});
            return;
        }
        const statement = database.prepare(requestData.sql);
        statements.set(newStatementId, statement);
        resultData.parameterCount = sqlite3.capi.sqlite3_bind_parameter_count(statement);
        for (let i = 0; i < statement.columnCount; i++) {
            resultData.columnNames.push(sqlite3.capi.sqlite3_column_name(statement, i));
        }
        postMessage({'id': id, data: resultData});
    } catch (error) {
        postMessage({'id': id, error: error.message});
    }
}

function stepRequest(id, requestData) {
    const statement = statements.get(requestData.statementId);
    if (!statement) {
        postMessage({'id': id, error: "Invalid statement ID: " + requestData.statementId});
        return;
    }
    try {
        const resultData = {
            'rows': [],
            'columnTypes': []
        };
        statement.reset();
        statement.clearBindings();
        for (let i = 0; i < requestData.bindings.length; i++) {
            statement.bind(i + 1, requestData.bindings[i]);
        }
        while (statement.step()) {
            if (!resultData.columnTypes.length) {
                for (let i = 0; i < statement.columnCount; i++) {
                    resultData.columnTypes.push(sqlite3.capi.sqlite3_column_type(statement, i));
                }
            }
            resultData.rows.push(statement.get([]));
        }
        announceCommittedWrites(statement);
        postMessage({'id': id, data: resultData});
    } catch (error) {
        postMessage({'id': id, error: error.message});
    }
}

function announceCommittedWrites(statement) {
    const database = statement.db;
    if (!sqlite3.capi.sqlite3_get_autocommit(database.pointer)) return;
    const totalChanges = sqlite3.capi.sqlite3_total_changes(database.pointer);
    if (totalChanges === (announcedTotalChanges.get(database) ?? 0)) return;
    announcedTotalChanges.set(database, totalChanges);
    databaseChanges.postMessage('changed');
}

function closeRequest(id, requestData) {
    if (requestData.statementId !== undefined && requestData.statementId != null) {
        const statement = statements.get(requestData.statementId);
        if (!statement) {
            postMessage({'id': id, error: "Invalid statement ID: " + requestData.statementId});
            return;
        }
        try {
            statement.finalize();
            statements.delete(requestData.statementId);
        } catch (error) {
            postMessage({'id': id, error: error.message});
        }
    }

    if (requestData.databaseId !== undefined && requestData.databaseId != null) {
        const database = databases.get(requestData.databaseId);
        if (!database) {
            postMessage({'id': id, error: "Invalid database ID: " + requestData.databaseId});
            return;
        }
        try {
            database.close();
            databases.delete(requestData.databaseId);
        } catch (error) {
            postMessage({'id': id, error: error.message});
        }
    }
}

const commandMap = {
    'open': openRequest,
    'prepare': prepareRequest,
    'step': stepRequest,
    'close': closeRequest,
};

function handleMessage(e) {
    const requestMsg = e.data;
    if (!Object.hasOwn(requestMsg, 'data') && requestMsg.data == null) {
        postMessage({'id': requestMsg.id, 'error': "Invalid request, missing 'data'."});
        return;
    }
    if (!Object.hasOwn(requestMsg.data, 'cmd') && requestMsg.data.cmd == null) {
        postMessage({'id': requestMsg.id, 'error': "Invalid request, missing 'cmd'."});
        return;
    }
    const command = requestMsg.data.cmd;
    const requestHandler = commandMap[command];
    if (requestHandler) {
        requestHandler(requestMsg.id, requestMsg.data);
    } else {
        postMessage(
            {'id': requestMsg.id, 'error': "Invalid request, unknown command: '" + command + "'."}
        );
    }
}

const messageQueue = [];
onmessage = (e) => {
    if (!storage) {
        messageQueue.push(e);
    } else {
        handleMessage(e);
    }
};

globalThis.sqlite3ApiConfig = {disable: {vfs: {'opfs-wl': true}}};

sqlite3InitModule().then(async instance => {
    sqlite3 = instance;
    storage = await createStorage(instance);
    while (messageQueue.length > 0) {
        handleMessage(messageQueue.shift());
    }
});
