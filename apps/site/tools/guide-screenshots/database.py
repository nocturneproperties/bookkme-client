import os, subprocess

CONTAINER = os.environ.get("DEV_DATABASE", "dev-database-1")


def sql(statements):
    command = 'mariadb -uroot -p"$MARIADB_ROOT_PASSWORD" --init-command="SET time_zone = \'+00:00\'" --batch --skip-column-names appointments'
    result = subprocess.run(["docker", "exec", "-i", CONTAINER, "sh", "-c", command], input=statements, capture_output=True, text=True)
    if result.returncode:
        raise RuntimeError(f"the dev database {CONTAINER!r} refused: {result.stderr.strip()}")
    return [line.split("\t") for line in result.stdout.splitlines()]


def key(identifier):
    return f"UNHEX('{identifier.replace('-', '')}')"
