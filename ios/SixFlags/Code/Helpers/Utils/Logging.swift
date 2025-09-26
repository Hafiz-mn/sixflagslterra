//
//  Logging.swift
//  SixFlags
//
//  Created by Robert Deans on 3/2/23.
//  Copyright © 2023 Fueled. All rights reserved.
//

// swiftlint:disable identifier_name

import OSLog

/// This method is functionally equivilent to the debug(_:) method.
func LogTrace(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().trace(
"""
TRACE 🐾
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// Use this method to write messages with the debug log level to the in-memory log store only.
func LogDebug(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().debug(
"""
DEBUG 🐛
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// Use this method to write messages with the debug log level to both the in-memory and on-disk log stores.
func LogVerbose(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().notice(
"""
NOTICE 📚
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// Use this method to write messages with the info log level to the in-memory log store only. If you use the log command line tool to collect your logs, the method also writes messages to the on-disk log store.
func LogInfo(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().info(
"""
INFO 📡
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// This method is functionally equivalent to the error(_:) method.
func LogWarning(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().warning(
"""
WARNING ⚠️
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// Use this method to write messages with the error log level to both the in-memory and on-disk log stores.
func LogError(_ message: @escaping @autoclosure () -> String, file: String = #file, function: String = #function, line: UInt = #line) {
#if !LOGS_DISABLED
	Logger().error(
"""
ERROR ❌
\(line):\(function):\(file)
\(message())
.
"""
	)
#endif
}

/// Use this method to write messages with the fault log level to both the in-memory and on-disk log stores.
func LogFatal(_ message: String, file: String = #file, function: String = #function, line: UInt = #line) -> Never {
#if !LOGS_DISABLED
	Logger().critical(
"""
FATAL ☢️
\(line):\(function):\(file)
\(message)
.
"""
	)
#endif
	fatalError(message)
}
