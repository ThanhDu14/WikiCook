/**
 * Feature 080 bookmarks and collections. Layers: controller -> service -> repository (explicit SQL on
 * NamedParameterJdbcTemplate: row locks, ON CONFLICT and bulk deletes are the point of this module); domain holds
 * the row records and the limits, dto the request/response records, port the implementation of 030's port.
 */
package com.wikicook.collection;
