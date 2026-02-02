<?php

/**
 * Build Script for Production
 * Handles: Recursive copy, CSS cleanup, CLJS release, fingerprinting, and HTML update.
 */

$src = dirname(__DIR__) . '/frontend/public';
$dst = dirname(__DIR__) . '/public';

// 1. Clear and Copy /frontend/public to /public
echo "--- Step 1: Syncing Files ---\n";
if (is_dir($dst)) {
	// Delete old public to start fresh (using a simple helper)
	recursiveDelete($dst);
}
recursiveCopy($src, $dst);

// 2. Delete input.css (not needed in production)
$inputCss = "$dst/css/input.css";
if (file_exists($inputCss)) {
	unlink($inputCss);
	echo "Removed $inputCss\n";
}

// 3. Manual Fingerprinting
echo "--- Step 3: Manual Fingerprinting ---\n";
$jsFilePath = "$dst/js/main.js";

if (file_exists($jsFilePath)) {
	// Generate a hash based on the file content
	$hash = substr(md5_file($jsFilePath), 0, 8);
	$hashedJsName = "main.$hash.js";
	$newJsPath = "$dst/js/$hashedJsName";

	// Rename the file: main.js -> main.abcdef12.js
	if (rename($jsFilePath, $newJsPath)) {
		echo "Renamed: main.js -> $hashedJsName\n";

		// Update HTML reference
		$htmlPath = "$dst/index.html";
		$htmlContent = file_get_contents($htmlPath);

		// Fix css path to public folder
		$updatedHtml = str_replace('css/style.css', 'public/css/style.css', $htmlContent);
		$updatedHtml = str_replace('js/main.js', "public/js/$hashedJsName", $updatedHtml);

		file_put_contents($htmlPath, $updatedHtml);

		echo "HTML updated successfully.\n";
	}
} else {
	echo "Error: main.js not found at $jsFilePath\n";
}

echo "\nBuild Successful! Production files ready in /public\n";

// --- Helper Functions ---

function recursiveCopy($src, $dst)
{
	if (!is_dir($dst)) mkdir($dst, 0777, true);
	$dir = opendir($src);
	while (false !== ($file = readdir($dir))) {
		if (($file != '.') && ($file != '..')) {
			if (is_dir($src . '/' . $file)) {
				recursiveCopy($src . '/' . $file, $dst . '/' . $file);
			} else {
				copy($src . '/' . $file, $dst . '/' . $file);
			}
		}
	}
	closedir($dir);
}

function recursiveDelete($dir)
{
	if (!is_dir($dir)) return;
	$files = array_diff(scandir($dir), array('.', '..'));
	foreach ($files as $file) {
		(is_dir("$dir/$file")) ? recursiveDelete("$dir/$file") : unlink("$dir/$file");
	}
	return rmdir($dir);
}
