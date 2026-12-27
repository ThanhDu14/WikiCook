"""python3 -m unittest test_scraper (no network)"""
import unittest

from bs4 import BeautifulSoup

from scraper import find_videos

A = "https://www.youtube.com/watch?v=EK2moSzxKOg"
B = "https://youtu.be/abcdefghijk"


def videos(body):
    return find_videos(BeautifulSoup(f"<main><h1>Món</h1>{body}</main>", "lxml"))


class FindVideos(unittest.TestCase):
    def test_link_after_the_conclusion(self):
        self.assertEqual(videos(f'<h3>Bước 1: Trộn</h3><p>Trộn.</p><h2>Kết</h2><p>Chúc ngon.</p><p><a href="{A}">{A}</a></p>'), [A])

    def test_link_in_a_step_as_plain_text(self):
        self.assertEqual(videos(f"<h3>Bước 1</h3><p>{A}</p>"), [A])

    def test_embedded_player(self):
        self.assertEqual(videos('<iframe src="https://www.youtube.com/embed/EK2moSzxKOg?rel=0"></iframe>'), [A])

    def test_page_order_without_repeats(self):
        self.assertEqual(videos(f"<p>{B}</p><p>{A}</p><p>{B}</p>"), [B, A])

    def test_ignores_channels_related_recipes_and_the_page_frame(self):
        page = (f'<header><a href="{A}">x</a></header><p>kênh youtube Bà Mẹ Quê</p>'
                f'<p><a href="https://www.youtube.com/@bameque">https://www.youtube.com/@bameque</a></p>'
                f'<section><a href="{A}">Món liên quan</a></section><footer><a href="{B}">y</a></footer>')
        self.assertEqual(videos(page), [])


if __name__ == "__main__":
    unittest.main()
