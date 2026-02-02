<?php

/**
 * Build Script for Production
 * Handles: recursive copy, CSS cleanup, asset fingerprinting, and HTML reference updates.
 */

$src = dirname(__DIR__) . '/frontend/public';
$dst = dirname(__DIR__) . '/public';

// 1) Clear and copy /frontend/public -> /public
echo "--- Step 1: Syncing Files ---\n";
if (is_dir($dst)) {
	// Delete old public folder to start fresh
	recursiveDelete($dst);
}
recursiveCopy($src, $dst);

// 2) Remove input.css (not needed in production)
$inputCss = "$dst/css/input.css";
if (file_exists($inputCss)) {
	unlink($inputCss);
	echo "Removed $inputCss\n";
}

echo "--- Step 2: Fingerprinting Assets ---\n";

// 3) Fingerprint main.js
$jsFilePath = "$dst/js/main.js";
if (!file_exists($jsFilePath)) {
	echo "Error: main.js not found at $jsFilePath\n";
	exit(1);
}

$jsHash = substr(md5_file($jsFilePath), 0, 8);
$hashedJsName = "main.$jsHash.js";
$newJsPath = "$dst/js/$hashedJsName";

if (!rename($jsFilePath, $newJsPath)) {
	echo "Error: failed to rename main.js\n";
	exit(1);
}
echo "Renamed: main.js -> $hashedJsName\n";

// 4) Fingerprint style.css
$cssFilePath = "$dst/css/style.css";
if (!file_exists($cssFilePath)) {
	echo "Error: style.css not found at $cssFilePath\n";
	exit(1);
}

$cssHash = substr(md5_file($cssFilePath), 0, 8);
$hashedCssName = "style.$cssHash.css";
$newCssPath = "$dst/css/$hashedCssName";

if (!rename($cssFilePath, $newCssPath)) {
	echo "Error: failed to rename style.css\n";
	exit(1);
}
echo "Renamed: style.css -> $hashedCssName\n";

// 5) Update HTML references
echo "--- Step 3: Updating HTML ---\n";
$htmlPath = "$dst/index.html";
if (!file_exists($htmlPath)) {
	echo "Error: index.html not found at $htmlPath\n";
	exit(1);
}

$htmlContent = file_get_contents($htmlPath);
if ($htmlContent === false) {
	echo "Error: failed to read index.html\n";
	exit(1);
}

$updatedHtml = $htmlContent;

// Update CSS link
$updatedHtml = str_replace('css/style.css', "public/css/$hashedCssName", $updatedHtml);

// Update JS script
$updatedHtml = str_replace('js/main.js', "public/js/$hashedJsName", $updatedHtml);

file_put_contents($htmlPath, $updatedHtml, LOCK_EX);

echo "HTML updated successfully.\n";
echo "\nBuild Successful! Production files ready in /public\n";

// --- Helper Functions ---

/**
 * Recursively copy a directory.
 */
function recursiveCopy($src, $dst): void
{
	if (!is_dir($dst)) {
		mkdir($dst, 0755, true);
	}

	$dir = opendir($src);
	if ($dir === false) {
		throw new RuntimeException("Failed to open directory: $src");
	}

	while (false !== ($file = readdir($dir))) {
		if ($file === '.' || $file === '..') {
			continue;
		}

		$from = $src . '/' . $file;
		$to   = $dst . '/' . $file;

		if (is_dir($from)) {
			recursiveCopy($from, $to);
		} else {
			copy($from, $to);
		}
	}

	closedir($dir);
}

/**
 * Recursively delete a directory.
 */
function recursiveDelete($dir): void
{
	if (!is_dir($dir)) {
		return;
	}

	$files = array_diff(scandir($dir), ['.', '..']);
	foreach ($files as $file) {
		$path = "$dir/$file";
		if (is_dir($path)) {
			recursiveDelete($path);
		} else {
			unlink($path);
		}
	}

	rmdir($dir);
}
