<?php
/**
 * Router za PHP-ov ugradjeni server (php -S), koji se koristi u GitHub Actions.
 * Ugradjeni server ne cita .htaccess, pa ovaj fajl radi ono sto radi api/.htaccess
 * na Apache-u (XAMPP): svaki zahtev ka /magacin/api/... prosledjuje na api/index.php.
 */
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);

if (preg_match('#^/magacin/api(/|$)#', $path)) {
    $index = $_SERVER['DOCUMENT_ROOT'] . '/magacin/api/index.php';
    // Flight iz SCRIPT_NAME racuna osnovnu putanju (/magacin/api) i skida je sa URL-a
    $_SERVER['SCRIPT_NAME'] = '/magacin/api/index.php';
    $_SERVER['SCRIPT_FILENAME'] = $index;
    chdir(dirname($index));
    require $index;
    return true;
}

// Sve ostalo (stranice .php, slike, ...) server obradjuje na uobicajen nacin
return false;
