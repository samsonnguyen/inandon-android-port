import unittest
from decimal import Decimal

from playback_timeline import playback_events


class TimelineTests(unittest.TestCase):
    def test_skip_intermediate_state_and_next_title_keep_their_order(self):
        lines = [
            "100.000 1 I WebsocketManager: send=client:next",
            "100.014 1 I WebsocketManager: messages:server:select_change:2:1::00008507|34013649",
            "100.065 1 I WebsocketManager: messages:server:select_change:1:1:17|00008507|歌|人|1|其他|2:34013649",
        ]
        result = list(playback_events(lines))
        self.assertEqual([row[2] for row in result], ["next", "select_change", "select_change"])
        self.assertEqual(result[1][3], "pending=2 played=1 current= pending_ids=00008507,34013649")
        self.assertEqual(result[2][0], Decimal("0.065"))
        self.assertEqual(result[2][3], "pending=1 played=1 current=00008507 pending_ids=34013649")

    def test_reconnect_visible_without_session_data(self):
        lines = ["1.0 1 I WebsocketManager: send=client:0_private_session",
                 "1.1 1 I WebsocketManager: messages:server:phone_url:0:private",
                 "1.2 1 I WebsocketManager: messages:server:select_change:0:4::"]
        result = list(playback_events(lines))
        self.assertEqual([row[2] for row in result], ["0", "select_change"])
        self.assertNotIn("private", repr(result))
