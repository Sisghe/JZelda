"""Estrae lo ZIP in una cartella isolata e ricompila il progetto esportato."""
import argparse
import subprocess
import tempfile
import zipfile
from pathlib import Path, PurePosixPath

ROOT = Path(__file__).resolve().parents[1]


def validate(path):
    build = (ROOT / 'build').resolve()
    build.mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='zip-check-', dir=build) as temporary:
        stage = Path(temporary).resolve()
        assert stage.is_relative_to(build), 'Cartella temporanea fuori dal progetto'
        with zipfile.ZipFile(path) as archive:
            for entry in archive.infolist():
                name = PurePosixPath(entry.filename)
                assert not name.is_absolute() and '..' not in name.parts, 'Percorso ZIP non valido'
            assert archive.testzip() is None, 'CRC archivio errato'
            archive.extractall(stage)
        project = stage / 'JZelda'
        assert (project / '.project').is_file() and (project / '.classpath').is_file()
        sources = [str(p) for p in project.glob('src/**/*.java')]
        tests = [str(p) for p in project.glob('test/*.java')]
        subprocess.run(['javac', '-encoding', 'UTF-8', '--release', '11', '-d', 'bin', *sources, *tests], cwd=project, check=True)
        subprocess.run(['java', '-Djava.awt.headless=true', '-cp', 'bin', 'GameRegressionTest', 'zip'], cwd=project, check=True)
        subprocess.run(['java', '-cp', 'bin', 'StartupSmokeTest'], cwd=project, check=True)
        print(f'ZIP verificato: CRC, {len(sources)} sorgenti, configurazione Eclipse, regressione e main dalla cartella estratta.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('archive', type=Path, nargs='?', default=ROOT / 'dist/JZelda-esame.zip')
    validate(parser.parse_args().archive.resolve())
