class IndexedDBManager {
    constructor(config = {}) {
        this.config = {
            cacheKeyPrefix: 'mx_router_cache_',
            cacheTTL: 3600000 * 24, // 默认1天
            indexedDBName: 'mx-router-cache-db',
            stores: [{
                name: 'mx-router-cache-store',
                keyPath: 'key'
            }],
            ...config
        };
        this.db = null;
        this.ready = this._initializeDB();
    }

    async _initializeDB() {
        return new Promise((resolve, reject) => {
            const request = indexedDB.open(
                this.config.indexedDBName,
                this.config.cacheVersion || 1
            );

            request.onerror = (event) => {
                reject(`DB open failed: ${event.target.error}`);
            };

            request.onsuccess = (event) => {
                this.db = event.target.result;
                resolve();
            };

            request.onupgradeneeded = (event) => {
                const db = event.target.result;
                this.config.stores.forEach(storeConfig => {
                    if (!db.objectStoreNames.contains(storeConfig.name)) {
                        db.createObjectStore(storeConfig.name, {
                            keyPath: storeConfig.keyPath
                        });
                    }
                });
            };
        });
    }

    async _executeWithTransaction(storeName, mode, operation) {
        await this.ready;
        if (!this.db) throw new Error('Database not initialized');
        if (!['readonly', 'readwrite'].includes(mode)) {
            throw new Error('Invalid transaction mode');
        }

        return new Promise((resolve, reject) => {
            const transaction = this.db.transaction([storeName], mode);
            transaction.onerror = (event) => reject(event.target.error);

            const store = transaction.objectStore(storeName);
            const request = operation(store);

            request.onsuccess = (event) => resolve(event.target.result);
            request.onerror = (event) => reject(event.target.error);
        });
    }

    async _executeWithTransactionAll(storeName, mode, operation) {
        await this.ready;
        if (!this.db) throw new Error('Database not initialized');
        if (!['readonly', 'readwrite'].includes(mode)) {
            throw new Error('Invalid transaction mode');
        }

        return new Promise((resolve, reject) => {
            const transaction = this.db.transaction([storeName], mode);
            transaction.onerror = (event) => reject(event.target.error);

            const store = transaction.objectStore(storeName);
            const operationResult = operation(store);

            // 处理operation返回的Promise
            if (operationResult instanceof Promise) {
                operationResult.then(resolve).catch(reject);
            } else {
                // 非Promise操作直接返回结果
                resolve(operationResult);
            }
        });
    }

    async setItem(storeName, key, value, customTTL) {
        const fullKey = this.config.cacheKeyPrefix + key;
        const item = {
            key: fullKey,
            value,
            ttl: customTTL || this.config.cacheTTL,
            timestamp: Date.now()
        };
        return this._executeWithTransaction(
            storeName,
            'readwrite',
            store => store.put(item)
        );
    }

    async getItem(storeName, key) {
        const fullKey = this.config.cacheKeyPrefix + key;
        const result = await this._executeWithTransaction(
            storeName,
            'readonly',
            store => store.get(fullKey)
        );

        if (!result || this._isExpired(result)) {
            if (result) await this.deleteItem(storeName, key);
            return null;
        }
        return result.value;
    }

    async deleteItem(storeName, key) {
        const fullKey = this.config.cacheKeyPrefix + key;
        return this._executeWithTransaction(
            storeName,
            'readwrite',
            store => store.delete(fullKey)
        );
    }

    async clearStore(storeName) {
        return this._executeWithTransaction(
            storeName,
            'readwrite',
            store => store.clear()
        );
    }

    async getAllItems(storeName) {
        return this._executeWithTransactionAll(
            storeName,
            'readonly',
            (store) => new Promise((resolve) => {
                const items = [];
                const request = store.openCursor();

                request.onsuccess = (event) => {
                    const cursor = event.target.result;
                    if (cursor) {
                        // 检查数据是否过期
                        const item = cursor.value;
                        if (!this._isExpired(item)) {
                            items.push({
                                key: item.key.replace(this.config.cacheKeyPrefix, ''),
                                value: item.value
                            });
                        }
                        cursor.continue();
                    } else {
                        resolve(items);
                    }
                };

                request.onerror = (event) => {
                    resolve([]); // 出错时返回空数组
                };
            })
        );
    }


    _isExpired(item) {
        return item.ttl > 0 && (Date.now() - item.timestamp) > item.ttl;
    }

    async close() {
        this.db?.close();
    }
}
